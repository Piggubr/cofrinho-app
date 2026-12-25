import { Component, computed, inject, signal, effect, untracked } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Lancamentos } from '../../core/ui/lancamentos';
import { Focar } from '../../core/ui/focar';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { FinanceService } from '../../core/api/finance.service';
import { AuthService } from '../../core/auth/auth.service';
import { BankingService } from '../../core/api/banking.service';
import { PluggyConnectService } from '../../core/banking/pluggy-connect.service';
import { Cofrinho, ContaBancaria, Gasto, Visao } from '../../core/api/models';
import { MoedaPipe, MoedaService } from '../../core/ui/moeda';
import { AvisosDoMes } from './avisos-do-mes';
import { ResumoDoMesCard } from './resumo-do-mes';
import { MetaDoAno } from './meta-do-ano';
import { PrimeirosPassos } from './primeiros-passos';
import { AindaDaParaGastar } from './ainda-da-para-gastar';
import { Objetivos } from './objetivos';
import { DataBrPipe } from '../../core/ui/data.pipe';
import { VERSAO_DO_AVISO } from '../../core/privacidade/aviso';
import { TETO_DE_ENTRADA, erroDeValor } from '../../core/ui/limites';
import { mensagemDeErro } from '../../core/ui/mensagem-de-erro';
import { hojeIso, mesKey, mesPorExtenso, somarMeses } from '../../core/ui/datas';
import { Icone } from '../../core/ui/icone';
import { PessoaPipe, PessoasDaFamilia } from '../../core/api/pessoas-da-familia';
import { IdDoBloco, PainelOrganizado } from '../../core/ui/painel';
import { GirlsMathDoPainel } from './girls-math-do-painel';
import { MetasDoPainel } from './metas-do-painel';
import { NotasDoPainel } from './notas-do-painel';
import { Carregando } from '../../core/ui/carregando';
import { Vazio } from '../../core/ui/vazio';
import { CampoDeValor } from '../../core/ui/campo-de-valor';

interface TotalPorCategoria {
  readonly categoria: string;
  readonly total: number;
  readonly fatia: number;
}

function totaisPorCategoria(gastos: readonly Gasto[]): TotalPorCategoria[] {
  const total = gastos.reduce((soma, gasto) => soma + gasto.valor, 0);
  const acumulado = new Map<string, number>();
  for (const gasto of gastos) {
    acumulado.set(gasto.categoria, (acumulado.get(gasto.categoria) ?? 0) + gasto.valor);
  }
  return [...acumulado.entries()]
    .map(([categoria, valor]) => ({
      categoria,
      total: valor,
      fatia: total > 0 ? Math.round((valor / total) * 100) : 0,
    }))
    .sort((a, b) => b.total - a.total);
}

/**
 * Painel inicial.
 *
 * <p>E a unica tela que o membro da familia alcanca, e para ele o backend devolve
 * apenas os proprios depositos, com o restante zerado. Por isso os blocos de gastos
 * e meta ficam escondidos nesse caso, em vez de mostrarem zeros sem sentido.</p>
 */
@Component({
  selector: 'app-dashboard',
  imports: [
    CampoDeValor,
    Focar,
    Icone,
    FormsModule,
    RouterLink,
    MoedaPipe,
    DataBrPipe,
    PessoaPipe,
    ResumoDoMesCard,
    PrimeirosPassos,
    MetaDoAno,
    AindaDaParaGastar,
    AvisosDoMes,
    Objetivos,
    MetasDoPainel,
    GirlsMathDoPainel,
    NotasDoPainel,
    Carregando,
    Vazio,
  ],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss',
})
export class Dashboard {
  protected readonly moeda = inject(MoedaService);
  private readonly finance = inject(FinanceService);
  protected readonly auth = inject(AuthService);
  private readonly banking = inject(BankingService);
  private readonly pluggy = inject(PluggyConnectService);
  private readonly painel = inject(PainelOrganizado);

  protected readonly carregando = signal(true);
  protected readonly erro = signal('');
  protected readonly cofrinho = signal<Cofrinho | null>(null);
  protected readonly gastos = signal<Gasto[]>([]);
  protected readonly metas = signal<Record<string, number>>({});
  protected readonly mesAtual = signal(mesKey(new Date()));
  /** Quem mora com alguem escolhe ver tudo, so o seu ou so o que e do casal. */
  protected readonly visao = signal<Visao>('tudo');
  protected readonly pessoas = inject(PessoasDaFamilia);

  protected readonly novoDeposito = signal<number | null>(null);
  protected readonly salvandoDeposito = signal(false);

  protected readonly openFinance = signal(false);
  protected readonly contas = signal<ContaBancaria[]>([]);
  protected readonly ocupadoComBancos = signal(false);
  protected readonly erroBancos = signal('');

  /** Soma por moeda: somar real com euro daria um numero sem sentido. */
  protected readonly saldoPorMoeda = computed(() => {
    const totais = new Map<string, number>();
    for (const conta of this.contas()) {
      totais.set(conta.moeda, (totais.get(conta.moeda) ?? 0) + conta.saldo);
    }
    return [...totais.entries()].map(([moeda, total]) => ({ moeda, total }));
  });

  protected mostra(bloco: IdDoBloco): boolean {
    return this.painel.posicoes().has(bloco);
  }

  protected ordem(bloco: IdDoBloco): number {
    return this.painel.posicoes().get(bloco) ?? 0;
  }

  protected readonly rotuloDoMes = computed(() => mesPorExtenso(this.mesAtual()));
  protected readonly totalGastoNoMes = computed(() =>
    this.gastos().reduce((soma, gasto) => soma + gasto.valor, 0),
  );
  protected readonly metaDoMes = computed(() => this.metas()[this.mesAtual()] ?? 0);
  /** Para o guia de primeiro uso: algum limite em qualquer mes, algum gasto ja lancado. */
  protected readonly temLimite = computed(() => Object.values(this.metas()).some((v) => v > 0));
  protected readonly temGasto = computed(
    () => this.gastos().length > 0 || (this.cofrinho()?.totalGastos ?? 0) > 0,
  );

  protected readonly progressoDaMeta = computed(() => {
    const meta = this.metaDoMes();
    if (meta <= 0) {
      return 0;
    }
    return Math.min(100, Math.round((this.totalGastoNoMes() / meta) * 100));
  });

  protected readonly estourouAMeta = computed(
    () => this.metaDoMes() > 0 && this.totalGastoNoMes() > this.metaDoMes(),
  );

  protected readonly porCategoria = computed(() => totaisPorCategoria(this.gastos()));

  /**
   * Comeco do mes (D-165): o mes de hoje ainda sem gasto mostra o mes anterior como
   * referencia, para o Painel nao parecer zerado. Some no primeiro gasto do mes.
   */
  protected readonly gastosDoMesPassado = signal<Gasto[]>([]);
  protected readonly mesPassado = computed(() => {
    const [ano, mes] = this.mesAtual().split('-').map(Number);
    return mesKey(somarMeses(new Date(ano, mes - 1, 1), -1));
  });
  protected readonly rotuloDoMesPassado = computed(() =>
    mesPorExtenso(this.mesPassado()).toLocaleLowerCase(),
  );
  protected readonly porCategoriaDoMesPassado = computed(() =>
    totaisPorCategoria(this.gastosDoMesPassado()),
  );
  protected readonly recentesDoMesPassado = computed(() =>
    [...this.gastosDoMesPassado()]
      .sort((a, b) => b.data.localeCompare(a.data) || b.registradoEm.localeCompare(a.registradoEm))
      .slice(0, 5),
  );

  constructor() {
    // Lancado pelo "+" com esta tela aberta: recarrega (a primeira leitura e so a inicial).
    const lancamentos = inject(Lancamentos);
    let primeira = true;
    effect(() => {
      lancamentos.versao();
      if (primeira) {
        primeira = false;
        return;
      }
      untracked(() => this.carregar());
    });
    this.carregar();
    this.carregarContas();
  }

  /** Cada banco e um compartilhamento novo: a autorizacao e pedida toda vez. */
  protected readonly pedindoAutorizacaoBanco = signal(false);

  protected conectarBanco(): void {
    this.erroBancos.set('');
    this.pedindoAutorizacaoBanco.set(true);
  }

  protected async autorizarBanco(): Promise<void> {
    this.pedindoAutorizacaoBanco.set(false);
    this.ocupadoComBancos.set(true);
    this.erroBancos.set('');
    try {
      const contas = await this.pluggy.conectar(VERSAO_DO_AVISO);
      if (contas) {
        this.contas.set(contas);
      }
    } catch (falha) {
      // Erro do widget chega como Error com texto proprio; erro da API, como resposta HTTP.
      this.erroBancos.set(
        mensagemDeErro(falha, falha instanceof Error ? falha.message : undefined),
      );
    } finally {
      this.ocupadoComBancos.set(false);
    }
  }

  /** Um banco por conexao, para o botao de desconectar nao repetir por conta. */
  protected readonly bancos = computed(() => {
    const unicos = new Map<string, string>();
    for (const conta of this.contas()) {
      unicos.set(conta.conexaoId, conta.instituicao);
    }
    return [...unicos].map(([conexaoId, instituicao]) => ({ conexaoId, instituicao }));
  });

  protected desconectarBanco(conexaoId: string, instituicao: string): void {
    if (
      !confirm(
        `Desconectar ${instituicao}? O Piggu para de ler este banco e apaga os saldos guardados.`,
      )
    ) {
      return;
    }
    this.ocupadoComBancos.set(true);
    this.erroBancos.set('');
    this.banking.desconectar(conexaoId).subscribe({
      next: (contas) => {
        this.contas.set(contas);
        this.ocupadoComBancos.set(false);
      },
      error: (falha) => {
        this.erroBancos.set(mensagemDeErro(falha));
        this.ocupadoComBancos.set(false);
      },
    });
  }

  protected sincronizarBancos(): void {
    this.ocupadoComBancos.set(true);
    this.erroBancos.set('');
    this.banking.sincronizar().subscribe({
      next: (contas) => {
        this.contas.set(contas);
        this.ocupadoComBancos.set(false);
      },
      error: (falha) => {
        this.erroBancos.set(mensagemDeErro(falha));
        this.ocupadoComBancos.set(false);
      },
    });
  }

  // Fora do forkJoin de proposito: Open Finance e opcional, e desligado ou fora do
  // ar nao pode derrubar o painel inteiro. Qualquer falha no status esconde o card.
  private carregarContas(): void {
    this.banking.status().subscribe({
      next: ({ habilitado }) => {
        this.openFinance.set(habilitado);
        if (!habilitado) {
          return;
        }
        this.banking.listarContas().subscribe({
          next: (contas) => this.contas.set(contas),
          error: (falha) => this.erroBancos.set(mensagemDeErro(falha)),
        });
      },
      error: () => this.openFinance.set(false),
    });
  }

  protected trocarMes(passo: number): void {
    const [ano, mes] = this.mesAtual().split('-').map(Number);
    this.mesAtual.set(mesKey(somarMeses(new Date(ano, mes - 1, 1), passo)));
    this.carregar();
  }

  protected trocarVisao(visao: Visao): void {
    this.visao.set(visao);
    this.carregar();
  }

  protected depositar(): void {
    const valor = this.novoDeposito();
    if (!valor || valor <= 0) {
      this.erro.set($localize`Digite um valor de depósito válido.`);
      return;
    }
    const erroNoValor = erroDeValor(valor, TETO_DE_ENTRADA);
    if (erroNoValor) {
      this.erro.set(erroNoValor);
      return;
    }

    this.salvandoDeposito.set(true);
    this.erro.set('');
    this.finance.depositar(valor, hojeIso()).subscribe({
      next: () => {
        this.novoDeposito.set(null);
        this.salvandoDeposito.set(false);
        this.recarregarCofrinho();
      },
      error: (falha) => {
        this.erro.set(mensagemDeErro(falha));
        this.salvandoDeposito.set(false);
      },
    });
  }

  protected excluirDeposito(id: string): void {
    if (!confirm($localize`Apagar este depósito?`)) {
      return;
    }
    this.finance.excluirDeposito(id).subscribe({
      next: () => this.recarregarCofrinho(),
      error: (falha) => this.erro.set(mensagemDeErro(falha)),
    });
  }

  protected recarregarCofrinho(): void {
    this.finance.consultarCofrinho().subscribe({
      next: (cofrinho) => this.cofrinho.set(cofrinho),
      error: (falha) => this.erro.set(mensagemDeErro(falha)),
    });
  }

  private carregarMesPassado(): void {
    this.gastosDoMesPassado.set([]);
    if (this.gastos().length || this.mesAtual() !== mesKey(new Date())) {
      return;
    }
    // So referencia: sem ele, fica o vazio de sempre.
    this.finance.listarGastos(this.mesPassado(), this.visao()).subscribe({
      next: (gastos) => this.gastosDoMesPassado.set(gastos),
      error: () => this.gastosDoMesPassado.set([]),
    });
  }

  private carregar(): void {
    this.carregando.set(true);
    this.erro.set('');

    // Tres chamadas independentes em paralelo. O backend antigo devolvia tudo de
    // uma vez em getData; agora cada recurso e um endpoint proprio e o navegador
    // dispara os tres ao mesmo tempo.
    forkJoin({
      cofrinho: this.finance.consultarCofrinho(),
      gastos: this.finance.listarGastos(this.mesAtual(), this.visao()),
      metas: this.finance.listarMetas(),
    }).subscribe({
      next: ({ cofrinho, gastos, metas }) => {
        this.cofrinho.set(cofrinho);
        this.gastos.set(gastos);
        this.metas.set(metas);
        this.carregando.set(false);
        this.carregarMesPassado();
      },
      error: (falha) => {
        this.erro.set(mensagemDeErro(falha));
        this.carregando.set(false);
      },
    });
  }
}
