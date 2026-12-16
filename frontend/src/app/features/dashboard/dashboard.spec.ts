import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { APP_CONFIG } from '../../core/config/app-config';
import { AuthService } from '../../core/auth/auth.service';
import { PessoasDaFamilia } from '../../core/api/pessoas-da-familia';
import { AuthFalso, usuarioDeTeste } from '../../testing/auth-falso';
import { Dashboard } from './dashboard';

/**
 * Painel: o Open Finance e opcional. Desligado, ou com o servico fora do ar, o card
 * de bancos nao aparece e o resto do painel segue normal.
 */
describe('Dashboard', () => {
  let http: HttpTestingController;

  let auth: AuthFalso;
  /** Sozinho, o painel nao oferece "Meu / Compartilhado"; o teste da visao liga a companhia. */
  const pessoas = { temCompanhia: signal(false), nome: () => '' };

  beforeEach(() => {
    pessoas.temCompanhia.set(false);
    auth = new AuthFalso();
    TestBed.configureTestingModule({
      imports: [Dashboard],
      providers: [
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: APP_CONFIG, useValue: { apiUrl: '/api', googleClientId: 'x' } },
        { provide: AuthService, useValue: auth },
        { provide: PessoasDaFamilia, useValue: pessoas },
      ],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  function abrir(gastosDoMesPassado: unknown[] = []) {
    const tela = TestBed.createComponent(Dashboard);
    tela.detectChanges();
    http
      .expectOne('/api/piggy-bank')
      .flush({ depositos: [], totalDepositos: 100, totalGastos: 0, saldo: 100 });
    http.expectOne((req) => req.url === '/api/expenses').flush([]);
    http.expectOne('/api/monthly-goals').flush({});
    // Mes de hoje vazio: busca o anterior como referencia (D-165).
    http.expectOne((req) => req.url === '/api/expenses').flush(gastosDoMesPassado);
    // Cards que buscam o proprio dado: aqui sem conteudo, cada um tem o proprio teste.
    tela.detectChanges();
    responderCards();
    return tela;
  }

  function responderCards(): void {
    for (const extra of http.match((req) =>
      /\/api\/(reports|bills|budgets|accounts|incomes\/receivables|piggy-bank\/goals|personal-goals|girls-math|notes)/.test(
        req.url,
      ),
    )) {
      extra.flush(extra.request.url.includes('reports') ? null : []);
    }
  }

  function cardDeBancos(tela: ReturnType<typeof abrir>): Element | null {
    return tela.nativeElement.querySelector('#titulo-bancos');
  }

  it('quem mora com alguem escolhe ver so o seu ou so o compartilhado', () => {
    pessoas.temCompanhia.set(true);
    const tela = abrir();
    http.expectOne('/api/banking/status').flush({ habilitado: false });
    tela.detectChanges();
    const pagina: HTMLElement = tela.nativeElement;
    const botoes = [...pagina.querySelectorAll<HTMLButtonElement>('.visao button')];
    expect(botoes.map((b) => b.textContent?.trim())).toEqual(['Tudo', 'Meu', 'Compartilhado']);

    botoes[2].click();
    tela.detectChanges();
    http
      .expectOne('/api/piggy-bank')
      .flush({ depositos: [], totalDepositos: 0, totalGastos: 0, saldo: 0 });
    const gastos = http.expectOne((req) => req.url === '/api/expenses');
    expect(gastos.request.params.get('visao')).toBe('casal');
    gastos.flush([]);
    http.expectOne('/api/monthly-goals').flush({});
    const passado = http.expectOne((req) => req.url === '/api/expenses');
    expect(passado.request.params.get('visao')).toBe('casal');
    passado.flush([]);
    tela.detectChanges();
    const resumo = http.expectOne((req) => req.url === '/api/reports/month');
    expect(resumo.request.params.get('visao')).toBe('casal');
    resumo.flush(null);
    responderCards();
  });

  it('sozinho, o painel nao mostra a escolha de visao', () => {
    const tela = abrir();
    http.expectOne('/api/banking/status').flush({ habilitado: false });
    tela.detectChanges();
    expect(tela.nativeElement.querySelector('.visao')).toBeNull();
  });

  it('Open Finance desligado: sem card e sem buscar contas', () => {
    const tela = abrir();
    http.expectOne('/api/banking/status').flush({ habilitado: false });
    tela.detectChanges();

    expect(cardDeBancos(tela)).toBeNull();
    http.expectNone('/api/banking/accounts');
  });

  it('servico de bancos fora do ar: sem card e sem mensagem de erro', () => {
    const tela = abrir();
    http.expectOne('/api/banking/status').flush(null, { status: 503, statusText: 'Indisponivel' });
    tela.detectChanges();

    expect(cardDeBancos(tela)).toBeNull();
    expect(tela.nativeElement.querySelector('[role="alert"]')).toBeNull();
  });

  it('Open Finance ligado: mostra as contas com o saldo na moeda da conta', () => {
    const tela = abrir();
    http.expectOne('/api/banking/status').flush({ habilitado: true });
    http.expectOne('/api/banking/accounts').flush([
      {
        id: 'c1',
        conexaoId: 'x1',
        instituicao: 'Nubank',
        nome: 'NuConta',
        tipo: 'CHECKING_ACCOUNT',
        numero: '',
        saldo: 1520.35,
        moeda: 'BRL',
        status: 'UPDATED',
        atualizadoEm: null,
      },
    ]);
    tela.detectChanges();

    expect(cardDeBancos(tela)).not.toBeNull();
    const texto = tela.nativeElement.textContent;
    expect(texto).toContain('NuConta');
    expect(texto).toContain('R$');
    expect(texto).toContain('1.520,35');
  });

  it('valores do cofrinho aparecem na moeda escolhida pela pessoa', () => {
    const tela = abrir();
    http.expectOne('/api/banking/status').flush({ habilitado: false });
    tela.detectChanges();

    expect(tela.nativeElement.textContent).toContain('€');
  });

  it('no gratuito o banco ja conectado ainda pode ser desconectado', () => {
    auth.usuario.set(usuarioDeTeste({ plano: 'GRATUITO', premiumAte: null }));
    vi.spyOn(window, 'confirm').mockReturnValue(true);
    const tela = abrir();
    http.expectOne('/api/banking/status').flush({ habilitado: true });
    http.expectOne('/api/banking/accounts').flush([
      {
        id: 'c1',
        conexaoId: 'x1',
        instituicao: 'Nubank',
        nome: 'NuConta',
        tipo: '',
        numero: '',
        saldo: 1,
        moeda: 'BRL',
        status: 'UPDATED',
        atualizadoEm: null,
      },
    ]);
    tela.detectChanges();

    [...tela.nativeElement.querySelectorAll('button')]
      .find((b: HTMLButtonElement) => b.textContent?.includes('Desconectar'))!
      .click();
    const pedido = http.expectOne('/api/banking/connections/x1');
    expect(pedido.request.method).toBe('DELETE');
    pedido.flush([]);
    tela.detectChanges();

    expect(tela.nativeElement.textContent).toContain('Nenhum banco conectado');
  });

  describe('comeco do mes (D-165)', () => {
    // Os gastos abaixo sao de outubro de 2026: o relogio fica em novembro para o
    // teste nao depender do dia em que roda.
    beforeEach(() => {
      vi.useFakeTimers({ toFake: ['Date'] });
      vi.setSystemTime(new Date(2026, 10, 15, 12, 0, 0));
    });
    afterEach(() => vi.useRealTimers());

    const gasto = (id: string, data: string, categoria: string, valor: number) => ({
      id,
      data,
      reciboId: '',
      estabelecimento: `Loja ${id}`,
      item: '',
      categoria,
      valor,
      tipo: 'GASTO',
      origem: 'MANUAL',
      usuario: null,
      registradoEm: `${data}T10:00:00`,
    });

    it('mes sem gasto mostra o anterior como referencia, com os cinco mais recentes', () => {
      const gastos = ['01', '02', '03', '04', '05', '06'].map((d, i) =>
        gasto(`g${i}`, `2026-10-${d}`, i % 2 ? 'Casa' : 'Mercado', 10 * (i + 1)),
      );
      const tela = abrir(gastos);
      http.expectOne('/api/banking/status').flush({ habilitado: false });
      tela.detectChanges();
      const pagina: HTMLElement = tela.nativeElement;
      const bloco = pagina.querySelector('.mes-passado');
      expect(bloco).not.toBeNull();
      const lojas = [...bloco!.querySelectorAll('.linha:not(.sem-borda) .linha-titulo')].map((e) =>
        e.textContent?.trim(),
      );
      expect(lojas).toEqual(['Loja g5', 'Loja g4', 'Loja g3', 'Loja g2', 'Loja g1']);
      expect(pagina.querySelector('#titulo-mes-passado')?.textContent).toContain('outubro');
      expect(pagina.textContent).toContain('Ver o ano');
    });

    it('sem gasto tambem no mes anterior, fica o vazio de sempre', () => {
      const tela = abrir([]);
      http.expectOne('/api/banking/status').flush({ habilitado: false });
      tela.detectChanges();
      expect(tela.nativeElement.querySelector('.mes-passado')).toBeNull();
    });
  });

  describe('ordem dos blocos', () => {
    const chave = `piggu_painel_${usuarioDeTeste().id}`;
    afterEach(() => localStorage.removeItem(chave));

    function ordemNaTela(tela: ReturnType<typeof abrir>, seletor: string): string {
      const bloco = (tela.nativeElement as HTMLElement).querySelector(seletor)?.closest('.bloco');
      return (bloco as HTMLElement | null)?.style.order ?? 'ausente';
    }

    it('segue a ordem do Perfil e some com o bloco escondido', () => {
      localStorage.setItem(
        chave,
        JSON.stringify([
          { id: 'notas', visivel: true },
          { id: 'cofrinho', visivel: true },
          { id: 'categorias', visivel: false },
        ]),
      );
      const tela = abrir();
      http.expectOne('/api/banking/status').flush({ habilitado: false });
      tela.detectChanges();

      expect(ordemNaTela(tela, 'app-notas-do-painel')).toBe('0');
      expect(ordemNaTela(tela, '#titulo-notas-painel')).toBe('0');
      expect(Number(ordemNaTela(tela, 'app-avisos-do-mes'))).toBeGreaterThan(1);
      // Fora do que estava salvo e desligado no padrao: so aparece se a pessoa ligar.
      expect(ordemNaTela(tela, 'app-metas-do-painel')).toBe('ausente');
      const titulos = [...tela.nativeElement.querySelectorAll('h2')].map((h: HTMLElement) =>
        h.textContent?.trim(),
      );
      expect(titulos).not.toContain('Por categoria');
      expect(titulos).toContain('Cofrinho');
    });
  });
});
