import {
  HttpErrorResponse,
  HttpEvent,
  HttpInterceptorFn,
  HttpRequest,
  HttpResponse,
} from '@angular/common/http';
import { Observable, delay, from, map, of, throwError } from 'rxjs';
import {
  AcertoDeDivisao,
  Compartilhamento,
  ContaFixa,
  ContaOuCartao,
  Familia,
  Fatura,
  Gasto,
  InfoDoPlano,
  GastoDoBanco,
  LinhaDoExtrato,
  ObjetivoDoCofrinho,
  Orcamento,
  ParDeTokens,
  Produto,
  RelatorioDoAno,
  ResumoDoMes,
  TransferenciaDoAcerto,
  Preferencias,
  Usuario,
} from '../core/api/models';
import { dataIso } from '../core/ui/datas';
import { TETO_DE_ENTRADA, TETO_DE_GASTO, TETO_DE_LIMITE, erroDeData, erroDeValor } from '../core/ui/limites';
import {
  CATEGORIAS_BASE,
  CATEGORIAS_DE_RECEITA,
  ContaDemo,
  EstadoDaDemo,
  ObjetivoDemo,
  FILMES_DO_CATALOGO,
  PRODUTOS_DO_CATALOGO,
  criarEstado,
  novoId,
} from './dados-da-demo';

/**
 * API falsa da demonstracao: responde todas as rotas /api com dados em memoria.
 *
 * <p>Escritas mudam o estado de verdade (lancar, apagar, pagar, resgatar...), entao da
 * para testar os fluxos. Recarregar o app volta tudo ao estado inicial. O que depende de
 * servico de fora (Pluggy, Stripe, apagar conta) responde que nao esta disponivel.</p>
 */

/** Erro no mesmo formato do backend: o app mostra a mensagem como mostraria a real. */
class ErroDaDemo extends Error {
  constructor(
    readonly status: number,
    mensagem: string,
    readonly codigo = 'DEMO',
  ) {
    super(mensagem);
  }
}

const INDISPONIVEL = 'Indisponível na demonstração: aqui os dados são de exemplo.';

// A API falsa le o corpo de qualquer pedido sem conhecer o tipo de cada um.
// eslint-disable-next-line @typescript-eslint/no-explicit-any
type Corpo = Record<string, any>;
type Rota = [string, RegExp, (pedido: HttpRequest<unknown>, partes: string[], corpo: Corpo) => unknown];

let estado: EstadoDaDemo = criarEstado();

/** Volta ao estado inicial (usado nos testes). */
export function reiniciarDemo(hoje = new Date()): void {
  estado = criarEstado(hoje);
}

/** Foto da demo: as de exemplo e as enviadas ficam em memoria como data URL. */
export function imagemDaDemo(assetId: string): string | null {
  return estado.imagens[assetId] ?? null;
}

export const apiDaDemo: HttpInterceptorFn = (pedido, proximo) => {
  const inicio = pedido.url.indexOf('/api/');
  if (inicio < 0) {
    return proximo(pedido);
  }
  const caminho = pedido.url.slice(inicio + 4).split('?')[0];
  return responder(pedido, caminho).pipe(delay(120));
};

function responder(pedido: HttpRequest<unknown>, caminho: string): Observable<HttpEvent<unknown>> {
  const corpo = (pedido.body ?? {}) as Corpo;
  for (const [metodo, padrao, tratar] of ROTAS) {
    const achou = metodo === pedido.method ? padrao.exec(caminho) : null;
    if (!achou) {
      continue;
    }
    try {
      const resposta = tratar(pedido, achou.slice(1), corpo);
      if (resposta instanceof Promise) {
        return from(resposta).pipe(map((dado) => new HttpResponse({ status: 200, body: dado, url: pedido.url })));
      }
      const status = resposta === undefined ? 204 : pedido.method === 'POST' ? 201 : 200;
      return of(new HttpResponse({ status, body: resposta ?? null, url: pedido.url }));
    } catch (erro) {
      return falhar(pedido, erro instanceof ErroDaDemo ? erro : new ErroDaDemo(500, 'Ocorreu um erro na demonstração.'));
    }
  }
  return falhar(pedido, new ErroDaDemo(404, INDISPONIVEL));
}

function falhar(pedido: HttpRequest<unknown>, erro: ErroDaDemo): Observable<never> {
  return throwError(
    () =>
      new HttpErrorResponse({
        status: erro.status,
        url: pedido.url,
        error: { erro: erro.message, codigo: erro.codigo, campos: [], momento: new Date().toISOString() },
      }),
  );
}

// ---------- Ajudantes ----------

/** Recusa o que o backend recusa (D-189): valor de 0,01 ate o teto e data de 2000 a hoje + 2 anos. */
function conferirValor(valor: unknown, teto: number): void {
  const erro = erroDeValor(Number(valor), teto);
  if (erro) throw new ErroDaDemo(400, erro, 'VALIDACAO');
}

function conferirData(data: unknown): void {
  const erro = erroDeData(String(data ?? ''));
  if (erro) throw new ErroDaDemo(400, erro, 'VALIDACAO');
}

/** Receita reenviada com o mesmo idDoEnvio: devolve a primeira resposta (D-192). */
const receitasPorEnvio = new Map<string, unknown>();

const hojeIso = () => dataIso(new Date());
const mesAtual = () => hojeIso().slice(0, 7);
const mesDe = (pedido: HttpRequest<unknown>) => pedido.params.get('mes') || mesAtual();
const arredondar = (v: number) => Math.round(v * 100) / 100;
const somar = (valores: number[]) => arredondar(valores.reduce((s, v) => s + v, 0));
const semAcento = (texto: string) =>
  texto.normalize('NFD').replace(/[̀-ͯ]/g, '').toLowerCase().trim();

function exigir<T>(valor: T | undefined, mensagem = 'Não encontrado.'): T {
  if (valor === undefined) {
    throw new ErroDaDemo(404, mensagem, 'NAO_ENCONTRADO');
  }
  return valor;
}

function remover<T extends { id: string }>(lista: T[], id: string): void {
  const indice = lista.findIndex((item) => item.id === id);
  if (indice < 0) {
    throw new ErroDaDemo(404, 'Não encontrado.', 'NAO_ENCONTRADO');
  }
  lista.splice(indice, 1);
}

function somarMes(mes: string, passo: number): string {
  const [ano, m] = mes.split('-').map(Number);
  const data = new Date(ano, m - 1 + passo, 1);
  return `${data.getFullYear()}-${String(data.getMonth() + 1).padStart(2, '0')}`;
}

function diaNoMes(mes: string, dia: number): string {
  const [ano, m] = mes.split('-').map(Number);
  const ultimo = new Date(ano, m, 0).getDate();
  return `${mes}-${String(Math.min(dia, ultimo)).padStart(2, '0')}`;
}

const doMes = (mes: string) => estado.gastos.filter((g) => g.data.startsWith(mes));
const categorias = () => [...CATEGORIAS_BASE, ...estado.categoriasExtras];

function categoriaValida(nome: string | null | undefined): string {
  return categorias().find((c) => semAcento(c) === semAcento(nome ?? '')) ?? 'Outros';
}

/** Categoria automatica: regra pelo item/estabelecimento (termo mais longo) e depois a ultima compra. */
function categoriaAutomatica(item: string, estabelecimento: string): string {
  const texto = ` ${semAcento(item)} ${semAcento(estabelecimento)} `;
  const regra = estado.regras
    .filter((r) => texto.includes(r.termo))
    .sort((a, b) => b.termo.length - a.termo.length)[0];
  if (regra) {
    return regra.categoria;
  }
  const anterior = [...estado.gastos].reverse().find((g) => semAcento(g.item) === semAcento(item));
  return anterior?.categoria ?? 'Outros';
}

// ---------- Calculos ----------

function resumo(mes: string): ResumoDoMes {
  const anterior = somarMes(mes, -1);
  const porCat = (m: string) => {
    const mapa: Record<string, number> = {};
    for (const g of doMes(m)) {
      mapa[g.categoria] = arredondar((mapa[g.categoria] ?? 0) + g.valor);
    }
    return mapa;
  };
  const agora = porCat(mes);
  const antes = porCat(anterior);
  const receitas = somar(estado.receitas.filter((r) => r.data.startsWith(mes)).map((r) => r.valor));
  const gastos = somar(Object.values(agora));
  const gastosAntes = somar(Object.values(antes));
  const sobra = arredondar(receitas - gastos);
  const hoje = new Date();
  const corrente = mes === mesAtual();
  // D-190: os fixos entram uma vez; os variaveis ate hoje seguem o ritmo do mes.
  const gastosFixos = somar(doMes(mes).filter((g) => g.tipo === 'Fixo').map((g) => g.valor));
  const ateHoje = doMes(mes).filter((g) => g.data <= hojeIso());
  const variaveisAteHoje = somar(ateHoje.filter((g) => g.tipo !== 'Fixo').map((g) => g.valor));
  const diasNoMes = new Date(hoje.getFullYear(), hoje.getMonth() + 1, 0).getDate();
  const projecao = corrente ? arredondar(gastosFixos + (variaveisAteHoje * diasNoMes) / hoje.getDate()) : null;
  const diaAnterior = Math.min(hoje.getDate(), new Date(hoje.getFullYear(), hoje.getMonth(), 0).getDate());
  const ateMesmoDia = corrente
    ? somar(doMes(anterior).filter((g) => Number(g.data.slice(8, 10)) <= diaAnterior).map((g) => g.valor))
    : null;
  const gastosAteHoje = somar(ateHoje.map((g) => g.valor));
  return {
    mes,
    receitas,
    gastos,
    sobra,
    taxaDePoupanca: receitas > 0 ? Math.round((sobra / receitas) * 1000) / 10 : null,
    gastosMesAnterior: gastosAntes,
    variacao: gastosAntes > 0 ? Math.round(((gastos - gastosAntes) / gastosAntes) * 1000) / 10 : null,
    projecaoDeGastos: projecao,
    gastosFixos,
    gastosAteMesmoDiaAnterior: ateMesmoDia,
    variacaoAteMesmoDia: ateMesmoDia ? Math.round(((gastosAteHoje - ateMesmoDia) / ateMesmoDia) * 1000) / 10 : null,
    porCategoria: Object.entries(agora)
      .map(([categoria, total]) => ({ categoria, total, anterior: antes[categoria] ?? 0 }))
      .sort((a, b) => b.total - a.total),
  };
}

function relatorioDoAno(ano: number): RelatorioDoAno {
  const meses = Array.from({ length: 12 }, (_, i) => {
    const mes = `${ano}-${String(i + 1).padStart(2, '0')}`;
    const r = resumo(mes);
    return { mes, receitas: r.receitas, gastos: r.gastos, sobra: r.sobra };
  });
  const porCategoria: Record<string, number> = {};
  for (const g of estado.gastos.filter((g) => g.data.startsWith(String(ano)))) {
    porCategoria[g.categoria] = arredondar((porCategoria[g.categoria] ?? 0) + g.valor);
  }
  const receitas = somar(meses.map((m) => m.receitas));
  const gastos = somar(meses.map((m) => m.gastos));
  return {
    ano,
    receitas,
    gastos,
    sobra: arredondar(receitas - gastos),
    meses,
    porCategoria: Object.entries(porCategoria)
      .map(([categoria, total]) => ({ categoria, total }))
      .sort((a, b) => b.total - a.total),
  };
}

function orcamentos(mes: string): Orcamento[] {
  return estado.orcamentos
    .map((o) => {
      const gasto = somar(doMes(mes).filter((g) => g.categoria === o.categoria).map((g) => g.valor));
      const percentual = Math.round((gasto / o.limite) * 100);
      const alerta: Orcamento['alerta'] = percentual >= 100 ? 'ESTOUROU' : percentual >= 80 ? 'ATENCAO' : 'OK';
      return { id: o.id, categoria: o.categoria, limite: o.limite, gasto, percentual, alerta };
    })
    .sort((a, b) => a.categoria.localeCompare(b.categoria));
}

function contasFixas(mes: string, tipo = 'GASTO'): ContaFixa[] {
  return estado.contasFixas
    .filter((c) => (c.tipo ?? 'GASTO') === tipo)
    .map((c) => {
      const vencimento = diaNoMes(mes, c.dia);
      const paga = estado.contasPagas.has(`${c.id}|${mes}`);
      const situacao: ContaFixa['situacao'] = paga ? 'PAGA' : vencimento < hojeIso() ? 'VENCIDA' : 'PENDENTE';
      return { ...c, vencimento, situacao };
    })
    .sort((a, b) => a.dia - b.dia);
}

function periodo(conta: ContaDemo, mes: string): Omit<Fatura, 'total' | 'paga'> {
  const fechamento = diaNoMes(mes, conta.fechamento!);
  const vespera = new Date(`${fechamento}T12:00:00`);
  vespera.setDate(vespera.getDate() - 1);
  const vencimento =
    conta.vencimento! > conta.fechamento! ? diaNoMes(mes, conta.vencimento!) : diaNoMes(somarMes(mes, 1), conta.vencimento!);
  return { mes, inicio: diaNoMes(somarMes(mes, -1), conta.fechamento!), ultimaCompra: dataIso(vespera), fechamento, vencimento };
}

function gastosDaFatura(conta: ContaDemo, mes: string): { fatura: Fatura; gastos: Gasto[] } {
  const p = periodo(conta, mes);
  const gastos = estado.gastos
    .filter((g) => g.contaId === conta.id && g.data >= p.inicio && g.data <= p.ultimaCompra)
    .sort((a, b) => a.data.localeCompare(b.data));
  const paga = !!conta.ultimaFaturaPaga && conta.ultimaFaturaPaga >= mes;
  return { fatura: { ...p, total: somar(gastos.map((g) => g.valor)), paga }, gastos };
}

function contaComFaturas(conta: ContaDemo): ContaOuCartao {
  if (conta.tipo !== 'CARTAO') {
    return { ...conta, faturaAberta: null, faturaAPagar: null };
  }
  const hoje = hojeIso();
  const aberta = hoje >= diaNoMes(mesAtual(), conta.fechamento!) ? somarMes(mesAtual(), 1) : mesAtual();
  const anterior = gastosDaFatura(conta, somarMes(aberta, -1)).fatura;
  return {
    ...conta,
    faturaAberta: gastosDaFatura(conta, aberta).fatura,
    faturaAPagar: anterior.vencimento < hoje ? null : anterior,
  };
}

function acerto(mes: string): AcertoDeDivisao[] {
  const pagou: Record<string, number> = {};
  const parte: Record<string, number> = {};
  for (const g of doMes(mes)) {
    const partes = estado.partes[g.id];
    if (!partes) {
      continue;
    }
    for (const [pessoa, valor] of Object.entries(partes)) {
      parte[pessoa] = arredondar((parte[pessoa] ?? 0) + valor);
      const quem = g.usuario ?? '';
      pagou[quem] = arredondar((pagou[quem] ?? 0) + valor);
    }
  }
  const pessoas = [...new Set([...Object.keys(pagou), ...Object.keys(parte)])];
  return pessoas
    .map((pessoa) => {
      const p = pagou[pessoa] ?? 0;
      const d = parte[pessoa] ?? 0;
      return { pessoa, pagou: p, parte: d, saldo: arredondar(p - d) };
    })
    .sort((a, b) => b.saldo - a.saldo);
}

/** Quem deve a quem, com o menor numero de transferencias (como DivisaoDeGastos). */
function transferencias(mes: string): TransferenciaDoAcerto[] {
  const devem = acerto(mes).filter((a) => a.saldo < 0).map((a) => ({ ...a, falta: -a.saldo }));
  const recebem = acerto(mes).filter((a) => a.saldo > 0).map((a) => ({ ...a, falta: a.saldo }));
  const lista: TransferenciaDoAcerto[] = [];
  while (devem.length && recebem.length) {
    const [de, para] = [devem[0], recebem[0]];
    const valor = arredondar(Math.min(de.falta, para.falta));
    lista.push({ de: de.pessoa, para: para.pessoa, valor });
    de.falta = arredondar(de.falta - valor);
    para.falta = arredondar(para.falta - valor);
    if (de.falta <= 0) devem.shift();
    if (para.falta <= 0) recebem.shift();
  }
  return lista;
}

function produtos(): Produto[] {
  const grupos: Record<string, Gasto[]> = {};
  for (const g of estado.gastos.filter((g) => !g.parcelas)) {
    (grupos[semAcento(g.item)] ??= []).push(g);
  }
  return Object.entries(grupos)
    .map(([chave, lista]) => {
      const precos = lista.map((g) => g.valor);
      const ultimo = lista[lista.length - 1];
      const anterior = lista[lista.length - 2];
      return {
        chave,
        nome: ultimo.item,
        categoria: ultimo.categoria,
        ultimo: ultimo.valor,
        menor: Math.min(...precos),
        maior: Math.max(...precos),
        media: arredondar(somar(precos) / precos.length),
        compras: lista.length,
        data: ultimo.data,
        variacao: anterior ? arredondar(ultimo.valor - anterior.valor) : 0,
      };
    })
    .sort((a, b) => b.compras - a.compras);
}

function cofrinho() {
  const depositos = [...estado.depositos].sort((a, b) => b.data.localeCompare(a.data));
  const primeiro = depositos.length ? depositos[depositos.length - 1].data : null;
  const totalDepositos = somar(depositos.map((d) => d.valor));
  const totalGastos = primeiro ? somar(estado.gastos.filter((g) => g.data >= primeiro).map((g) => g.valor)) : 0;
  return { depositos, totalDepositos, totalGastos, saldo: arredondar(totalDepositos - totalGastos) };
}

/** Espelha o ObjetivosService do backend: meses contam o atual e o do prazo; por mes arredonda para cima. */
function situacaoDoObjetivo(objetivo: ObjetivoDemo): ObjetivoDoCofrinho {
  const guardado = somar(estado.depositos.filter((d) => d.objetivo === objetivo.id).map((d) => d.valor));
  const falta = arredondar(Math.max(0, objetivo.alvo - guardado));
  const concluido = falta === 0;
  const percentual = Math.min(100, Math.floor((guardado * 100) / objetivo.alvo));
  let mesesRestantes: number | null = null;
  let porMes: number | null = null;
  let atrasado = false;
  if (objetivo.prazo) {
    const hoje = new Date();
    const [ano, mes] = objetivo.prazo.split('-').map(Number);
    mesesRestantes = Math.max(0, (ano - hoje.getFullYear()) * 12 + (mes - 1 - hoje.getMonth()) + 1);
    atrasado = !concluido && objetivo.prazo < hojeIso();
    porMes = Math.ceil((falta * 100) / Math.max(1, mesesRestantes)) / 100;
  }
  return { ...objetivo, guardado, falta, percentual, mesesRestantes, porMes, concluido, atrasado };
}

const LIMITE_DO_ASSISTENTE = 150;

function situacaoDoAssistente() {
  return {
    habilitado: true,
    autorizado: estado.assistenteAutorizado,
    limite: LIMITE_DO_ASSISTENTE,
    restantes: LIMITE_DO_ASSISTENTE - estado.perguntasAoAssistente,
  };
}

/** Na demo nao ha IA: tres respostas de exemplo, escolhidas pelo assunto da pergunta. */
function respostaDoAssistente(pergunta: string): { texto: string; tela: string | null } {
  const real = (valor: number) => valor.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
  const assunto = semAcento(pergunta);
  const mes = mesAtual();
  if (/objetivo|cofrinho|guardar|viagem/.test(assunto)) {
    const linhas = estado.objetivos.map(situacaoDoObjetivo).map((o) =>
      o.concluido
        ? `${o.nome}: concluído!`
        : `${o.nome}: faltam ${real(o.falta)}` + (o.porMes !== null ? `, guardando ${real(o.porMes)} por mês.` : '.'),
    );
    return { texto: linhas.length ? linhas.join('\n') : 'Você ainda não tem cofrinho por objetivo.', tela: 'painel' };
  }
  if (/orcamento|estour|limite/.test(assunto)) {
    const atencao = orcamentos(mes).filter((o) => o.alerta !== 'OK');
    const texto = atencao.length
      ? atencao.map((o) => `${o.categoria}: ${o.percentual}% do limite (${real(o.gasto)} de ${real(o.limite)}).`).join('\n')
      : 'Neste mês nenhuma categoria passou de 80% do limite.';
    return { texto, tela: 'orcamentos' };
  }
  const r = resumo(mes);
  const maior = r.porCategoria[0];
  return {
    texto:
      `Neste mês você gastou ${real(r.gastos)} e recebeu ${real(r.receitas)}.` +
      (maior ? ` A maior categoria é ${maior.categoria}, com ${real(maior.total)}.` : '') +
      ' (Na demonstração as respostas são de exemplo; no app, a IA responde a sua pergunta.)',
    tela: 'relatorios',
  };
}

function familia(): Familia {
  const membro = (u: Usuario) => ({ id: u.id, nome: u.nome, email: u.email, foto: u.foto, papel: u.role, premium: true });
  return {
    id: 'familia-demo',
    nome: estado.nomeDaFamilia,
    plano: 'PREMIUM',
    planoFamilia: true,
    membros: [membro(estado.titular), membro(estado.membro)],
    convites: estado.convites.map((c) => ({ ...c, familia: estado.nomeDaFamilia })),
  };
}

function plano(): InfoDoPlano {
  return {
    plano: 'PREMIUM',
    premiumAte: estado.titular.premiumAte,
    origem: 'WEB',
    reembolsoAte: null,
    diasDeTeste: 0,
    assinaturaDisponivel: false,
    site: { mensal: '19,90', anual: '199,00' },
    app: { mensal: '22,89', anual: '228,85' },
    gratuito: ['Gastos, receitas e contas fixas', 'Relatório do mês', '10 leituras de nota por mês'],
    premium: ['Open Finance', 'Notas sem limite', 'Orçamento por categoria', 'Relatório anual', 'Mural de fotos', 'Vários cofrinhos por objetivo', 'Assistente de IA', 'Sem anúncios nos apps'],
    planoFamilia: true,
    voceAssinou: true,
    familiaDisponivel: false,
    siteFamilia: { mensal: '39,99', anual: '399,90' },
    appFamilia: { mensal: '45,99', anual: '459,89' },
    planoCasal: false,
    casalDisponivel: false,
    siteCasal: { mensal: '29,90', anual: '299,00' },
    appCasal: { mensal: '34,39', anual: '343,85' },
    pessoasNoFamilia: 5,
    casaTemAssinatura: true,
  };
}

function tokens(): ParDeTokens {
  return { accessToken: 'token-da-demonstracao', expiresIn: 1800, usuario: estado.titular };
}

/** Alguns debitos recentes do banco de exemplo, sempre os mesmos ids para a reimportacao pular. */
function gastosDoBanco(): GastoDoBanco[] {
  const dia = (atras: number) => {
    const d = new Date();
    d.setDate(d.getDate() - atras);
    return d.toISOString().slice(0, 10);
  };
  const conta = 'Banco Exemplo · Conta corrente';
  return [
    { data: dia(1), descricao: 'Padaria Pão Quente', valor: 18.9, idExterno: 'pluggy:demo-1', conta, moeda: 'BRL' },
    { data: dia(3), descricao: 'Uber', valor: 27.5, idExterno: 'pluggy:demo-2', conta, moeda: 'BRL' },
    { data: dia(6), descricao: 'Farmácia', valor: 64.3, idExterno: 'pluggy:demo-3', conta, moeda: 'BRL' },
  ];
}

/** Le o CSV da importacao do jeito mais simples: data, descricao, valor (debito negativo). */
function previaDoExtrato(conteudo: string): LinhaDoExtrato[] {
  if (/<OFX>/i.test(conteudo)) {
    const linhas: LinhaDoExtrato[] = [];
    for (const bloco of conteudo.split(/<STMTTRN>/i).slice(1)) {
      const campo = (nome: string) => new RegExp(`<${nome}>([^<\\r\\n]*)`, 'i').exec(bloco)?.[1]?.trim() ?? '';
      const valor = Number(campo('TRNAMT').replace(',', '.'));
      if (!(valor < 0)) {
        continue;
      }
      const d = campo('DTPOSTED');
      const descricao = campo('MEMO') || campo('NAME') || 'Sem descrição';
      linhas.push(linha(`${d.slice(0, 4)}-${d.slice(4, 6)}-${d.slice(6, 8)}`, descricao, -valor, 'ofx:' + campo('FITID')));
    }
    return linhas;
  }
  const [cabecalho, ...resto] = conteudo.replace(/^\uFEFF/, '').split(/\r?\n/).filter((l) => l.trim());
  const sep = cabecalho?.includes(';') ? ';' : ',';
  const lidas = resto.map((l, i) => {
    const [data, descricao, valorTexto] = l.split(sep).map((c) => c.trim().replace(/^"|"$/g, ''));
    const iso = data.includes('/') ? data.split('/').reverse().join('-') : data.slice(0, 10);
    const limpo = valorTexto.replace(/[^0-9,.-]/g, '');
    const valor = Number(
      limpo.lastIndexOf(',') > limpo.lastIndexOf('.') ? limpo.replace(/\./g, '').replace(',', '.') : limpo.replace(/,/g, ''),
    );
    return { iso, descricao, valor, i };
  });
  const temSinal = lidas.some((l) => l.valor < 0);
  return lidas
    .filter((l) => !Number.isNaN(l.valor) && (!temSinal || l.valor < 0))
    .map((l) => linha(l.iso, l.descricao, Math.abs(l.valor), `csv:${l.iso}|${semAcento(l.descricao)}|${Math.abs(l.valor)}|${l.i}`));
}

function linha(data: string, descricao: string, valor: number, idExterno: string): LinhaDoExtrato {
  return {
    data,
    descricao,
    valor,
    idExterno,
    categoria: categoriaAutomatica(descricao, ''),
    jaImportada: estado.gastos.some((g) => (g as Gasto & { idExterno?: string }).idExterno === idExterno),
  };
}

function csvDoMes(mes: string): Blob {
  const celula = (v: string) => `"${(/^[=+\-@]/.test(v) ? "'" + v : v).replace(/"/g, '""')}"`;
  const linhas = doMes(mes).map((g) =>
    [g.data, celula(g.item), celula(g.categoria), String(g.valor).replace('.', ','), celula(g.estabelecimento)].join(';'),
  );
  return new Blob(['﻿' + ['data;item;categoria;valor;estabelecimento', ...linhas].join('\n')], { type: 'text/csv' });
}

/** Grava o lancamento: parcelas viram uma linha por mes; divisao em partes iguais. */
function lancar(corpo: Corpo): Gasto[] {
  const parcelas = Number(corpo['parcelas'] ?? 1) || 1;
  const reciboId = corpo['reciboId'] ?? novoId('recibo');
  const estabelecimento = corpo['estabelecimento'] ?? '';
  const novos: Gasto[] = [];
  for (const item of (corpo['itens'] ?? []) as Corpo[]) {
    const manual = (corpo['origem'] ?? 'Manual') === 'Manual' && item['categoria'];
    const categoria = manual ? categoriaValida(item['categoria']) : categoriaAutomatica(item['item'], estabelecimento);
    const valor = Number(item['valor']);
    const parcela = Math.floor((valor / parcelas) * 100) / 100;
    for (let i = 0; i < parcelas; i++) {
      const data = new Date(`${corpo['data']}T12:00:00`);
      data.setMonth(data.getMonth() + i);
      novos.push({
        id: novoId('gasto'),
        data: dataIso(data),
        reciboId,
        estabelecimento,
        item: item['item'],
        categoria,
        valor: i === parcelas - 1 ? arredondar(valor - parcela * (parcelas - 1)) : parcela,
        tipo: item['tipo'] ?? 'Variavel',
        origem: corpo['origem'] ?? 'Manual',
        usuario: estado.titular.id,
        compartilhado: Boolean(corpo['compartilhado']),
        registradoEm: new Date().toISOString(),
        contaId: corpo['contaId'] ?? null,
        parcela: parcelas > 1 ? i + 1 : null,
        parcelas: parcelas > 1 ? parcelas : null,
        moedaOriginal: item['moedaOriginal'] ?? null,
        valorOriginal: item['valorOriginal'] ?? null,
      });
    }
  }
  const dividir = (corpo['dividirCom'] ?? []) as string[];
  for (const gasto of novos) {
    if (dividir.length) {
      estado.partes[gasto.id] = Object.fromEntries(dividir.map((pessoa) => [pessoa, arredondar(gasto.valor / dividir.length)]));
    }
  }
  estado.gastos.push(...novos);
  return novos;
}

const COTACOES: Record<string, number> = { BRL: 1, USD: 5.5, EUR: 6.0, GBP: 7.0, ARS: 0.0055, CLP: 0.0058, UYU: 0.14, JPY: 0.036 };

// ---------- Rotas ----------

const ID = '([^/]+)';

const ROTAS: Rota[] = [
  // Sessao: sempre a Ana, titular Premium.
  ['POST', /^\/auth\/(google|apple|entrar|cadastro|refresh)$/, () => tokens()],
  ['PUT', /^\/me\/pais$/, (_p, _x, c) => {
    estado.titular = { ...estado.titular, pais: (c as { pais: string }).pais, cpfInformado: true };
    return estado.titular;
  }],
  ['PUT', /^\/auth\/me\/senha$/, () => {
    estado.titular = { ...estado.titular, temSenha: true };
    return estado.titular;
  }],
  ['POST', /^\/auth\/logout$/, () => undefined],
  ['POST', /^\/auth\/senha\/(esqueci|redefinir)$/, () => undefined],
  ['GET', /^\/auth\/me$/, () => estado.titular],
  ['PUT', /^\/auth\/me\/preferences$/, (_p, _x, c) => {
    estado.titular = { ...estado.titular, preferencias: { ...estado.titular.preferencias, ...(c as Usuario['preferencias']) } };
    return estado.titular;
  }],
  ['PUT', /^\/auth\/me\/alerts$/, (_p, _x, c) => {
    estado.titular = { ...estado.titular, avisos: c as { email: boolean; push: boolean } };
    return estado.titular;
  }],
  ['PUT', /^\/auth\/me\/sharing$/, (_p, _x, c) => {
    const compartilhamento: Compartilhamento = {
      mostraTudoAoParceiro: Boolean(c['mostrarTudoAoParceiro']),
      compartilharPorPadrao: Boolean(c['compartilharPorPadrao']),
    };
    estado.titular = { ...estado.titular, compartilhamento };
    return estado.titular;
  }],
  ['PUT', /^\/auth\/me\/modules$/, (_p, _x, c) => {
    const modulos = (c as { modulos: Preferencias['modulos'] }).modulos;
    estado.titular = { ...estado.titular, preferencias: { ...estado.titular.preferencias, modulos } };
    return estado.titular;
  }],
  // Foto de perfil: so nesta aba, como o resto da demo.
  ['PUT', /^\/me\/foto$/, (_p, _x, c) => {
    estado.titular = { ...estado.titular, foto: `data:image/jpeg;base64,${String(c['imagemBase64'])}`, fotoPropria: true };
    return estado.titular;
  }],
  ['DELETE', /^\/me\/foto$/, () => {
    estado.titular = { ...estado.titular, foto: null, fotoPropria: false };
    return estado.titular;
  }],
  ['PUT', /^\/me\/foto\/google$/, () => {
    estado.titular = { ...estado.titular, foto: null, fotoPropria: false };
    return estado.titular;
  }],
  ['PUT', /^\/me\/termos$/, (_p, _x, c) => {
    estado.titular = { ...estado.titular, termosAceitos: String(c['versao']) };
    return estado.titular;
  }],
  ['GET', /^\/me\/export$/, () => new Blob([JSON.stringify({ aviso: 'Dados de exemplo da demonstração', gastos: estado.gastos }, null, 2)], { type: 'application/json' })],
  ['DELETE', /^\/me$/, () => { throw new ErroDaDemo(422, INDISPONIVEL); }],
  ['GET', /^\/users$/, () => [estado.titular, estado.membro]],

  // Familia
  ['GET', /^\/family$/, () => familia()],
  ['PUT', /^\/family$/, (_p, _x, c) => { estado.nomeDaFamilia = String(c['nome'] || estado.nomeDaFamilia); return familia(); }],
  ['POST', /^\/family\/invites$/, (_p, _x, c) => {
    estado.convites.push({ id: novoId('convite'), email: String(c['email']).toLowerCase(), venceEm: dataIso(new Date(Date.now() + 7 * 86_400_000)) });
    return familia();
  }],
  ['DELETE', new RegExp(`^/family/invites/${ID}$`), (_p, [id]) => { remover(estado.convites, id); return familia(); }],
  ['DELETE', new RegExp(`^/family/members/${ID}$`), () => { throw new ErroDaDemo(422, INDISPONIVEL); }],
  ['PUT', new RegExp(`^/family/members/${ID}/role$`), () => { throw new ErroDaDemo(422, INDISPONIVEL); }],
  ['GET', /^\/family\/invites\/mine$/, () => []],
  ['GET', /^\/(family\/)?history$/, () => []],
  ['POST', /^\/family\/(leave|invites\/.+\/accept|partnership\/(accept|decline))$/, () => { throw new ErroDaDemo(422, INDISPONIVEL); }],

  // Plano e pagamento: nada sai para a Stripe.
  ['GET', /^\/billing\/plan$/, () => plano()],
  ['POST', /^\/billing\/(checkout|portal|refund)$/, () => { throw new ErroDaDemo(422, 'Pagamento indisponível na demonstração: esta conta de exemplo já é Premium.'); }],

  // Open Finance: contas de exemplo; conectar banco de verdade nao.
  ['GET', /^\/banking\/status$/, () => ({ habilitado: true })],
  ['GET', /^\/banking\/accounts$/, () => estado.bancos],
  ['POST', /^\/banking\/sync$/, () => estado.bancos],
  ['GET', /^\/banking\/transactions$/, () => gastosDoBanco()],
  ['POST', /^\/banking\/(connect-token|items)$/, () => { throw new ErroDaDemo(422, 'Conectar banco (Pluggy) fica indisponível na demonstração. As contas abaixo são de exemplo.'); }],
  ['DELETE', new RegExp(`^/banking/connections/${ID}$`), (_p, [id]) => { estado.bancos = estado.bancos.filter((b) => b.conexaoId !== id); return estado.bancos; }],

  // Gastos
  ['GET', /^\/expenses\/search$/, (p) => {
    const termo = semAcento(p.params.get('q') ?? '');
    return termo.length < 2 ? [] : estado.gastos
      .filter((g) => semAcento(`${g.item} ${g.estabelecimento}`).includes(termo))
      .sort((a, b) => b.data.localeCompare(a.data))
      .slice(0, 20);
  }],
  ['GET', /^\/expenses\/splits$/, (p) => acerto(mesDe(p))],
  ['GET', /^\/expenses\/splits\/transfers$/, (p) => transferencias(mesDe(p))],
  ['GET', /^\/expenses\/export$/, (p) => csvDoMes(mesDe(p))],
  ['POST', /^\/expenses\/import\/preview$/, (_p, _x, c) => previaDoExtrato(String(c['conteudo'] ?? ''))],
  ['POST', /^\/expenses\/import\/preview-lines$/, (_p, _x, c) =>
    (c['linhas'] as LinhaDoExtrato[]).map((l) => linha(l.data, l.descricao, l.valor, l.idExterno))],
  ['DELETE', /^\/expenses\/import\/card-statement\/consent$/, () => null],
  // Conferir a fatura: o PDF nao e lido; a resposta de exemplo mostra os quatro grupos (Premium).
  ['POST', /^\/expenses\/import\/card-statement$/, () => {
    const mes = hojeIso().slice(0, 7);
    const l = (dia: number, descricao: string, valor: number, extra: Corpo = {}) => ({
      data: diaNoMes(mes, dia), descricao, valor, tipo: 'COMPRA', parcelaNumero: null, parcelaTotal: null,
      situacao: 'FALTA', gastoId: null, gastoDescricao: null, gastoData: null, categoria: 'Outros',
      idExterno: `fatura:demo${dia}${descricao.length}`, ...extra,
    });
    const linhas = [
      l(3, 'Padaria Estrela', 18.9, { categoria: 'Mercado' }),
      l(5, 'Loja de Eletronicos 2/5', 119.8, { parcelaNumero: 2, parcelaTotal: 5, categoria: 'Compras' }),
      l(8, 'Posto Boa Viagem', 150, { situacao: 'CONFIRA', gastoDescricao: 'Posto', gastoData: diaNoMes(mes, 9), categoria: 'Transporte' }),
      l(10, 'Anuidade do cartao', 39.9, { tipo: 'TARIFA' }),
      l(2, 'Mercado Bom Preco', 212.35, { situacao: 'JA_LANCADA', gastoDescricao: 'Mercado', gastoData: diaNoMes(mes, 2), categoria: 'Mercado' }),
      l(4, 'Cinema Central', 48, { situacao: 'JA_LANCADA', gastoDescricao: 'Cinema', gastoData: diaNoMes(mes, 4), categoria: 'Lazer' }),
    ];
    const conta = (situacao: string) => linhas.filter((x) => x.situacao === situacao).length;
    const total = Math.round(linhas.reduce((soma, x) => soma + x.valor, 0) * 100) / 100;
    return {
      banco: 'desconhecido', vencimento: diaNoMes(mes, 28), total, somaLida: total, origem: 'PROPRIA', aviso: null,
      contagem: { compras: 5, tarifas: 1, ignoradas: 0, jaLancadas: conta('JA_LANCADA'), confira: conta('CONFIRA'), faltam: conta('FALTA') },
      linhas,
    };
  }],
  ['POST', /^\/expenses\/import$/, (_p, _x, c) => {
    const linhas = (c['linhas'] ?? []) as Corpo[];
    let importados = 0;
    for (const l of linhas) {
      if (estado.gastos.some((g) => (g as Gasto & { idExterno?: string }).idExterno === l['idExterno'])) {
        continue;
      }
      const [novo] = lancar({ data: l['data'], origem: l['categoria'] ? 'Manual' : 'Extrato', contaId: c['contaId'], itens: [{ item: l['descricao'], valor: l['valor'], categoria: l['categoria'] }] });
      Object.assign(novo, { origem: 'Extrato', idExterno: l['idExterno'] });
      importados++;
    }
    return { importados, pulados: linhas.length - importados };
  }],
  ['GET', /^\/expenses$/, (p) => {
    const mes = p.params.get('mes');
    const visao = p.params.get('visao');
    return (mes ? doMes(mes) : estado.gastos)
      .filter((g) => visao !== 'meu' || g.usuario === estado.titular.id)
      .filter((g) => visao !== 'casal' || g.compartilhado).sort((a, b) => b.data.localeCompare(a.data) || b.registradoEm.localeCompare(a.registradoEm));
  }],
  ['POST', /^\/expenses$/, (_p, _x, c) => {
    conferirData(c['data']);
    ((c['itens'] ?? []) as Corpo[]).forEach((item) => conferirValor(item['valor'], TETO_DE_GASTO));
    const novos = lancar(c);
    if (c['recorrente']) {
      for (const g of novos) {
        const id = novoId('fixa');
        estado.contasFixas.push({ id, descricao: g.item, categoria: g.categoria, valor: g.valor, dia: Number(g.data.slice(8)), automatico: true, contaId: g.contaId });
        estado.contasPagas.add(`${id}|${g.data.slice(0, 7)}`);
      }
    }
    return novos;
  }],
  ['PUT', new RegExp(`^/expenses/${ID}$`), (_p, [id], c) => {
    const gasto = exigir(estado.gastos.find((g) => g.id === id), 'Gasto não encontrado.');
    conferirValor(c['valor'], TETO_DE_GASTO);
    Object.assign(gasto, { item: c['item'], categoria: categoriaValida(c['categoria']), valor: Number(c['valor']) });
    return gasto;
  }],
  ['DELETE', new RegExp(`^/expenses/${ID}$`), (p, [id]) => {
    const gasto = exigir(estado.gastos.find((g) => g.id === id), 'Gasto não encontrado.');
    const apagar = p.params.get('proximas') && gasto.parcelas
      ? estado.gastos.filter((g) => g.reciboId === gasto.reciboId && g.item === gasto.item && g.parcelas === gasto.parcelas && g.parcela! >= gasto.parcela!)
      : [gasto];
    apagar.forEach((g) => { remover(estado.gastos, g.id); delete estado.partes[g.id]; });
  }],
  ['POST', new RegExp(`^/expenses/${ID}/virar-receita$`), (_p, [id]) => {
    const gasto = exigir(estado.gastos.find((g) => g.id === id), 'Gasto não encontrado.');
    if (gasto.parcelas) throw new ErroDaDemo(422, 'Gasto parcelado não vira receita. Apague as parcelas e lance a receita.', 'BusinessException');
    const receita = { id: novoId('receita'), data: gasto.data, descricao: gasto.item, categoria: 'Outros', valor: gasto.valor, usuario: estado.titular.id };
    estado.receitas.push(receita);
    remover(estado.gastos, gasto.id);
    delete estado.partes[gasto.id];
    return receita;
  }],

  // Categorias e regras
  ['GET', /^\/categories$/, () => ({ categorias: categorias() })],
  ['POST', /^\/categories$/, (_p, _x, c) => {
    const nome = String(c['nome'] ?? '').trim();
    if (nome.length < 2 || categorias().some((x) => semAcento(x) === semAcento(nome))) {
      throw new ErroDaDemo(422, 'Essa opção já existe.');
    }
    estado.categoriasExtras.push(nome);
    return { categorias: categorias() };
  }],
  ['GET', /^\/categories\/rules$/, () => [...estado.regras].sort((a, b) => a.termo.localeCompare(b.termo))],
  ['PUT', /^\/categories\/rules$/, (_p, _x, c) => {
    const termo = semAcento(String(c['termo'] ?? ''));
    if (termo.length < 2) {
      throw new ErroDaDemo(422, 'Digite um termo válido para a regra.');
    }
    const existente = estado.regras.find((r) => r.termo === termo);
    if (existente) {
      existente.categoria = categoriaValida(c['categoria']);
      return existente;
    }
    const nova = { id: novoId('regra'), termo, categoria: categoriaValida(c['categoria']) };
    estado.regras.push(nova);
    return nova;
  }],
  ['DELETE', new RegExp(`^/categories/rules/${ID}$`), (_p, [id]) => remover(estado.regras, id)],

  // Receitas
  ['GET', /^\/incomes\/categories$/, () => CATEGORIAS_DE_RECEITA],
  ['GET', /^\/incomes$/, (p) => estado.receitas.filter((r) => r.data.startsWith(mesDe(p))).sort((a, b) => b.data.localeCompare(a.data))],
  ['POST', /^\/incomes$/, (_p, _x, c) => {
    const envio = c['idDoEnvio'] as string | undefined;
    if (envio && receitasPorEnvio.has(envio)) {
      return receitasPorEnvio.get(envio);
    }
    conferirValor(c['valor'], TETO_DE_ENTRADA);
    if (c['segundoValor'] != null) conferirValor(c['segundoValor'], TETO_DE_ENTRADA);
    conferirData(c['data']);
    const receita = { id: novoId('receita'), data: c['data'], descricao: c['descricao'], categoria: c['categoria'] || 'Outros', valor: Number(c['valor']), usuario: estado.titular.id };
    estado.receitas.push(receita);
    if (c['recorrente']) {
      const id = novoId('fixa');
      const segunda = c['segundoDia'] ? { segundoDia: Number(c['segundoDia']), segundoValor: Number(c['segundoValor']) } : {};
      estado.contasFixas.push({ id, descricao: receita.descricao, categoria: receita.categoria, valor: receita.valor, dia: Number(receita.data.slice(8)), automatico: true, tipo: 'RECEITA', ...segunda });
      estado.contasPagas.add(`${id}|${receita.data.slice(0, 7)}`);
    }
    if (envio) receitasPorEnvio.set(envio, receita);
    return receita;
  }],
  ['GET', /^\/incomes\/receivables$/, () => [...estado.aReceber].sort((a, b) => a.data.localeCompare(b.data))],
  ['POST', /^\/incomes\/receivables$/, (_p, _x, c) => {
    conferirValor(c['valor'], TETO_DE_ENTRADA);
    conferirData(c['data']);
    const conta = { id: novoId('receber'), quem: String(c['quem']), descricao: c['descricao'] ?? '', valor: Number(c['valor']), data: c['data'] };
    estado.aReceber.push(conta);
    return conta;
  }],
  ['POST', new RegExp(`^/incomes/receivables/${ID}/receive$`), (_p, [id]) => {
    const conta = exigir(estado.aReceber.find((a) => a.id === id), 'Valor a receber não encontrado.');
    remover(estado.aReceber, id);
    const receita = { id: novoId('receita'), data: hojeIso(), descricao: conta.descricao ? `${conta.quem} · ${conta.descricao}` : conta.quem, categoria: 'Reembolso', valor: conta.valor, usuario: estado.titular.id };
    estado.receitas.push(receita);
    return receita;
  }],
  ['DELETE', new RegExp(`^/incomes/receivables/${ID}$`), (_p, [id]) => remover(estado.aReceber, id)],
  ['DELETE', new RegExp(`^/incomes/${ID}$`), (_p, [id]) => remover(estado.receitas, id)],

  // Relatorios
  ['GET', /^\/reports\/month$/, (p) => resumo(mesDe(p))],
  ['GET', /^\/reports\/year$/, (p) => relatorioDoAno(Number(p.params.get('ano')) || new Date().getFullYear())],

  // Contas fixas
  ['GET', /^\/bills$/, (p) => contasFixas(mesDe(p), p.params.get('tipo') ?? 'GASTO')],
  ['POST', /^\/bills$/, (_p, _x, c) => {
    conferirValor(c['valor'], TETO_DE_GASTO);
    estado.contasFixas.push({ id: novoId('fixa'), descricao: c['descricao'], categoria: categoriaValida(c['categoria']), valor: Number(c['valor']), dia: Number(c['dia']), automatico: !!c['automatico'] });
  }],
  ['DELETE', new RegExp(`^/bills/${ID}$`), (_p, [id]) => remover(estado.contasFixas, id)],
  ['POST', new RegExp(`^/bills/${ID}/pay$`), (p, [id]) => {
    const conta = exigir(estado.contasFixas.find((c) => c.id === id), 'Conta não encontrada.');
    const mes = mesDe(p);
    if (estado.contasPagas.has(`${id}|${mes}`)) {
      throw new ErroDaDemo(409, 'Essa conta já foi paga neste mês.');
    }
    estado.contasPagas.add(`${id}|${mes}`);
    if (conta.tipo === 'RECEITA') {
      estado.receitas.push({ id: novoId('receita'), data: diaNoMes(mes, conta.dia), descricao: conta.descricao, categoria: conta.categoria, valor: conta.valor, usuario: estado.titular.id });
      return null;
    }
    const [gasto] = lancar({ data: diaNoMes(mes, conta.dia), origem: 'Conta fixa', contaId: conta.contaId ?? null, itens: [{ item: conta.descricao, categoria: conta.categoria, valor: conta.valor, tipo: 'Fixo' }] });
    gasto.categoria = conta.categoria;
    return gasto;
  }],

  // Orcamentos
  ['GET', /^\/budgets$/, (p) => orcamentos(mesDe(p))],
  ['PUT', /^\/budgets$/, (_p, _x, c) => {
    conferirValor(c['limite'], TETO_DE_LIMITE);
    const categoria = categoriaValida(c['categoria']);
    const existente = estado.orcamentos.find((o) => o.categoria === categoria);
    if (existente) {
      existente.limite = Number(c['limite']);
    } else {
      estado.orcamentos.push({ id: novoId('orc'), categoria, limite: Number(c['limite']) });
    }
  }],
  ['DELETE', new RegExp(`^/budgets/${ID}$`), (_p, [id]) => remover(estado.orcamentos, id)],

  // Contas e cartoes
  ['GET', /^\/accounts$/, () => estado.contas.map(contaComFaturas).sort((a, b) => a.nome.localeCompare(b.nome))],
  ['POST', /^\/accounts$/, (_p, _x, c) => {
    const cartao = c['tipo'] === 'CARTAO';
    const conta: ContaDemo = { id: novoId('conta'), nome: String(c['nome']), tipo: cartao ? 'CARTAO' : 'CONTA', fechamento: cartao ? Number(c['fechamento'] ?? (Number(c['vencimento']) > 7 ? Number(c['vencimento']) - 7 : Number(c['vencimento']) + 24)) : null, vencimento: cartao ? Number(c['vencimento']) : null };
    conta.compartilhado = Boolean(c['compartilhado']);
    estado.contas.push(conta);
    return contaComFaturas(conta);
  }],
  ['PUT', new RegExp(`^/accounts/${ID}/sharing$`), (_p, [id], c) => {
    const conta = exigir(estado.contas.find((c) => c.id === id), 'Conta ou cartão não encontrado.');
    conta.compartilhado = Boolean(c['compartilhado']);
    return contaComFaturas(conta);
  }],
  ['DELETE', new RegExp(`^/accounts/${ID}$`), (_p, [id]) => {
    remover(estado.contas, id);
    estado.gastos.filter((g) => g.contaId === id).forEach((g) => (g.contaId = null));
  }],
  ['GET', new RegExp(`^/accounts/${ID}/statement$`), (p, [id]) => {
    const conta = exigir(estado.contas.find((c) => c.id === id), 'Conta ou cartão não encontrado.');
    if (conta.tipo !== 'CARTAO') {
      throw new ErroDaDemo(422, 'Fatura só existe para cartão.');
    }
    return gastosDaFatura(conta, mesDe(p));
  }],
  ['PUT', new RegExp(`^/accounts/${ID}/statement/paid$`), (p, [id]) => {
    const conta = exigir(estado.contas.find((c) => c.id === id), 'Conta ou cartão não encontrado.');
    const mes = mesDe(p);
    if (!conta.ultimaFaturaPaga || conta.ultimaFaturaPaga < mes) {
      conta.ultimaFaturaPaga = mes;
    }
  }],
  ['DELETE', new RegExp(`^/accounts/${ID}/statement/paid$`), (p, [id]) => {
    const conta = exigir(estado.contas.find((c) => c.id === id), 'Conta ou cartão não encontrado.');
    const mes = mesDe(p);
    if (conta.ultimaFaturaPaga && conta.ultimaFaturaPaga >= mes) {
      conta.ultimaFaturaPaga = somarMes(mes, -1);
    }
  }],

  // Metas, cofrinho, notas, produtos
  // Sempre uma copia: devolver o mesmo objeto faz o signal da tela nao ver a mudanca.
  ['GET', /^\/monthly-goals$/, () => ({ ...estado.metas })],
  ['PUT', /^\/monthly-goals$/, (_p, _x, c) => { conferirValor(c['limite'], TETO_DE_LIMITE); estado.metas[String(c['mes'])] = Number(c['limite']); return { ...estado.metas }; }],
  ['GET', /^\/piggy-bank$/, () => cofrinho()],
  ['POST', /^\/piggy-bank\/deposits$/, (_p, _x, c) => {
    conferirValor(c['valor'], TETO_DE_ENTRADA);
    if (c['data']) conferirData(c['data']);
    const objetivo = (c['objetivo'] as string | undefined) ?? null;
    if (objetivo) {
      exigir(estado.objetivos.find((o) => o.id === objetivo), 'Objetivo não encontrado.');
    }
    const deposito = { id: novoId('deposito'), data: c['data'] || hojeIso(), valor: Number(c['valor']), usuario: estado.titular.id, registradoEm: new Date().toISOString(), objetivo };
    estado.depositos.push(deposito);
    return deposito;
  }],
  ['DELETE', new RegExp(`^/piggy-bank/deposits/${ID}$`), (_p, [id]) => remover(estado.depositos, id)],
  ['GET', /^\/piggy-bank\/goals$/, () => estado.objetivos.map(situacaoDoObjetivo)],
  ['POST', /^\/piggy-bank\/goals$/, (_p, _x, c) => {
    const objetivo = { id: novoId('objetivo'), nome: String(c['nome']), alvo: Number(c['alvo']), prazo: (c['prazo'] as string | null) || null };
    estado.objetivos.push(objetivo);
    return situacaoDoObjetivo(objetivo);
  }],
  ['PUT', new RegExp(`^/piggy-bank/goals/${ID}$`), (_p, [id], c) => {
    const objetivo = exigir(estado.objetivos.find((o) => o.id === id), 'Objetivo não encontrado.');
    Object.assign(objetivo, { nome: String(c['nome']), alvo: Number(c['alvo']), prazo: (c['prazo'] as string | null) || null });
  }],
  ['DELETE', new RegExp(`^/piggy-bank/goals/${ID}$`), (_p, [id]) => {
    remover(estado.objetivos, id);
    estado.depositos.filter((d) => d.objetivo === id).forEach((d) => (d.objetivo = null));
  }],
  // Assistente: respostas montadas aqui, sem IA, a partir dos dados de exemplo.
  ['GET', /^\/assistant$/, () => situacaoDoAssistente()],
  ['POST', /^\/assistant\/consent$/, () => { estado.assistenteAutorizado = true; return situacaoDoAssistente(); }],
  ['POST', /^\/assistant\/ask$/, (_p, _x, c) => {
    if (c['autorizoIa'] === true) {
      estado.assistenteAutorizado = true;
    }
    if (!estado.assistenteAutorizado) {
      throw new ErroDaDemo(422, 'Autorize o envio ao assistente para continuar.', 'CONSENTIMENTO_NECESSARIO');
    }
    estado.perguntasAoAssistente++;
    return { ...respostaDoAssistente(String(c['pergunta'] ?? '')), restantes: situacaoDoAssistente().restantes };
  }],
  ['GET', /^\/notes$/, () => estado.notas],
  ['POST', /^\/notes$/, (_p, _x, c) => {
    const nota = { id: novoId('nota'), titulo: c['titulo'], texto: c['texto'] ?? '', data: c['data'] ?? null, valor: Number(c['valor'] ?? 0), categoria: c['categoria'] ?? 'Outros', gastoId: null, usuario: estado.titular.id, criadoEm: new Date().toISOString() };
    estado.notas.push(nota);
    return nota;
  }],
  ['DELETE', new RegExp(`^/notes/${ID}$`), (_p, [id]) => remover(estado.notas, id)],
  ['GET', /^\/products\/price-check$/, (p) => {
    const produto = produtos().find((x) => x.chave === semAcento(p.params.get('item') ?? ''));
    if (!produto) {
      return null;
    }
    const valor = Number(p.params.get('valor'));
    const percentual = Math.round(((valor - produto.media) / produto.media) * 100);
    return { media: produto.media, compras: produto.compras, percentual, acima: produto.compras >= 2 && percentual > 15 };
  }],
  ['GET', /^\/products$/, () => produtos()],

  // Leitura de nota: devolve um cupom de exemplo.
  ['GET', /^\/receipts\/usage$/, () => ({ usadas: estado.leiturasNoMes, limite: 10, restantes: null })],
  ['POST', /^\/receipts\/parse$/, () => {
    estado.leiturasNoMes++;
    return {
      reciboId: novoId('recibo'),
      estabelecimento: 'Supermercado Bom Preço',
      data: hojeIso(),
      itens: [
        { item: 'Arroz 5kg', categoria: 'Alimentação', valor: 27.9 },
        { item: 'Feijão carioca 1kg', categoria: 'Alimentação', valor: 8.49 },
        { item: 'Café 500g', categoria: 'Alimentação', valor: 18.9 },
        { item: 'Detergente', categoria: 'Outros', valor: 2.79 },
      ],
      origem: 'OCR',
      aviso: 'Demonstração: este é um cupom de exemplo, a foto não foi lida.',
      leiturasRestantes: null,
    };
  }],

  // Cambio sem rede
  ['GET', /^\/exchange-rate\/currencies$/, () => {
    const nomes = new Intl.DisplayNames(['pt-BR'], { type: 'currency' });
    return Object.keys(COTACOES).map((codigo) => ({ codigo, nome: nomes.of(codigo) ?? codigo }));
  }],
  ['GET', /^\/exchange-rate$/, (p) => {
    const de = p.params.get('de') ?? 'USD';
    const para = p.params.get('para') ?? 'BRL';
    return { de, para, taxa: Math.round(((COTACOES[de] ?? 1) / (COTACOES[para] ?? 1)) * 10000) / 10000, data: hojeIso(), fonte: 'Demonstração', estimativa: true, desatualizada: false };
  }],

  // Minhas metas (so o mes atual) e Girls Math
  ['GET', /^\/personal-goals$/, () => estado.metasDoMes],
  ['POST', /^\/personal-goals$/, (_p, _x, c) => salvarMetaDoMes(null, c)],
  ['PUT', new RegExp(`^/personal-goals/${ID}$`), (_p, [id], c) => salvarMetaDoMes(id, c)],
  ['DELETE', new RegExp(`^/personal-goals/${ID}$`), (_p, [id]) => remover(estado.metasDoMes, id)],
  ['GET', /^\/girls-math$/, () => [...estado.girlsMath].sort((a, b) => b.data.localeCompare(a.data))],
  ['POST', /^\/girls-math$/, (_p, _x, c) => {
    const fotoAssetId = c['imageBase64'] ? guardarImagem(c) : null;
    const item = { id: novoId('gm'), produto: String(c['produto']), loja: String(c['loja'] ?? ''), valor: Number(c['valor']), data: String(c['data'] ?? hojeIso()), fotoAssetId, temFoto: fotoAssetId !== null };
    estado.girlsMath.push(item);
    return item;
  }],
  ['DELETE', new RegExp(`^/girls-math/${ID}$`), (_p, [id]) => remover(estado.girlsMath, id)],

  // Lugares
  ['GET', /^\/places\/tags$/, () => [...estado.marcadores]],
  ['POST', /^\/places\/tags$/, (_p, _x, c) => { estado.marcadores.push(String(c['nome'])); return [...estado.marcadores]; }],
  ['GET', /^\/places$/, () => [...estado.lugares].sort((a, b) => b.data.localeCompare(a.data))],
  ['POST', /^\/places$/, (_p, _x, c) => salvarLugar(null, c)],
  ['PUT', new RegExp(`^/places/${ID}$`), (_p, [id], c) => salvarLugar(id, c)],
  ['DELETE', new RegExp(`^/places/${ID}$`), (_p, [id]) => remover(estado.lugares, id)],

  // Filmes
  ['GET', /^\/movies\/search$/, (p) => {
    const termo = semAcento(p.params.get('busca') ?? p.params.get('q') ?? '');
    return FILMES_DO_CATALOGO.filter((f) => semAcento(f.titulo).includes(termo));
  }],
  ['GET', /^\/movies\/random$/, () => FILMES_DO_CATALOGO[Math.floor(Math.random() * FILMES_DO_CATALOGO.length)]],
  ['GET', /^\/movies$/, () => estado.filmes],
  ['POST', /^\/movies$/, (_p, _x, c) => {
    if (estado.filmes.some((f) => f.tmdbId === c['tmdbId'])) {
      throw new ErroDaDemo(422, 'Esse filme já está na lista.');
    }
    const filme = { id: novoId('filme'), tmdbId: c['tmdbId'], titulo: c['titulo'], ano: c['ano'] ?? '', poster: '', nota: Number(c['nota'] ?? 0), sinopse: c['sinopse'] ?? '', assistido: false, avaliacoes: {}, usuario: estado.titular.id };
    estado.filmes.push(filme);
    return filme;
  }],
  ['PATCH', new RegExp(`^/movies/${ID}/watched$`), (p, [id]) => {
    const filme = exigir(estado.filmes.find((f) => f.id === id));
    filme.assistido = p.params.get('assistido') !== 'false';
    return filme;
  }],
  ['PUT', new RegExp(`^/movies/${ID}/rating$`), (_p, [id], c) => {
    const filme = exigir(estado.filmes.find((f) => f.id === id));
    filme.avaliacoes = { ...filme.avaliacoes, [estado.titular.id]: Number(c['nota']) };
    return filme;
  }],
  ['DELETE', new RegExp(`^/movies/${ID}$`), (_p, [id]) => remover(estado.filmes, id)],

  // Compras
  ['GET', /^\/shopping\/catalog$/, (p) => {
    const termo = semAcento(p.params.get('busca') ?? p.params.get('q') ?? '');
    return PRODUTOS_DO_CATALOGO.filter((x) => semAcento(`${x.nome} ${x.marca}`).includes(termo));
  }],
  ['GET', /^\/shopping\/items$/, (p) => {
    const lista = p.params.get('lista');
    return estado.compras.filter((c) => !lista || c.lista === lista);
  }],
  ['POST', /^\/shopping\/items$/, (_p, _x, c) => {
    const item = { id: novoId('compra'), item: c['item'], quantidade: c['quantidade'] ?? '', lista: c['lista'] === 'Desejos' ? 'Desejos' as const : 'Compras' as const, comprado: false, marca: c['marca'] ?? '', imagem: c['imagem'] ?? '', codigo: c['codigo'] ?? '', usuario: estado.titular.id };
    estado.compras.push(item);
    return item;
  }],
  ['PATCH', new RegExp(`^/shopping/items/${ID}/purchased$`), (p, [id]) => {
    const item = exigir(estado.compras.find((c) => c.id === id));
    item.comprado = p.params.get('comprado') !== 'false';
    return item;
  }],
  ['DELETE', new RegExp(`^/shopping/items/${ID}$`), (_p, [id]) => remover(estado.compras, id)],

  // Mural e arquivos
  ['GET', /^\/feed$/, (p) => {
    const mes = p.params.get('mes');
    return estado.fotos.filter((f) => !mes || f.mesKey === mes).sort((a, b) => b.criadoEm.localeCompare(a.criadoEm));
  }],
  ['POST', /^\/feed$/, (_p, _x, c) => {
    const assetId = guardarImagem(c);
    const foto = { id: novoId('feed'), mesKey: c['mesKey'] || mesAtual(), assetId, legenda: '', usuario: estado.titular.id, criadoEm: new Date().toISOString() };
    estado.fotos.push(foto);
    return foto;
  }],
  ['PATCH', new RegExp(`^/feed/${ID}/caption$`), (_p, [id], c) => {
    const foto = exigir(estado.fotos.find((f) => f.id === id));
    foto.legenda = String(c['legenda'] ?? '');
    return foto;
  }],
  ['DELETE', new RegExp(`^/feed/${ID}$`), (_p, [id]) => remover(estado.fotos, id)],
  ['POST', /^\/assets$/, (_p, _x, c) => ({ id: guardarImagem(c), contentType: c['mimeType'] ?? 'image/jpeg', tamanho: String(c['imageBase64'] ?? '').length, contexto: c['contexto'] ?? '', criadoEm: new Date().toISOString() })],
  ['GET', new RegExp(`^/assets/${ID}/content$`), (_p, [id]) => fetch(exigir(estado.imagens[id])).then((r) => r.blob())],
  ['DELETE', new RegExp(`^/assets/${ID}$`), (_p, [id]) => { delete estado.imagens[id]; }],

  // Fofocoins e premios
  ['GET', /^\/coins$/, () => ({ saldo: estado.moedas, historico: [...estado.movimentos].sort((a, b) => b.data.localeCompare(a.data)) })],
  ['POST', /^\/coins\/adjustments$/, (_p, _x, c) => {
    const valor = Number(c['valor']);
    estado.moedas += valor;
    estado.movimentos.push({ id: novoId('moeda'), data: hojeIso(), valor, motivo: String(c['motivo'] ?? ''), usuario: estado.titular.id });
    return { saldo: estado.moedas, historico: [...estado.movimentos].sort((a, b) => b.data.localeCompare(a.data)) };
  }],
  ['GET', /^\/prizes\/redemptions$/, () => estado.resgates],
  ['POST', new RegExp(`^/prizes/${ID}/redemptions$`), (_p, [id]) => {
    const premio = exigir(estado.premios.find((x) => x.id === id), 'Prêmio não encontrado.');
    if (estado.moedas < premio.preco) {
      throw new ErroDaDemo(422, 'Moedas insuficientes para esse prêmio.', 'SALDO_INSUFICIENTE');
    }
    estado.moedas -= premio.preco;
    estado.movimentos.push({ id: novoId('moeda'), data: hojeIso(), valor: -premio.preco, motivo: `Resgate: ${premio.nome}`, usuario: estado.titular.id });
    const resgate = { id: novoId('resgate'), premio: premio.nome, preco: premio.preco, usuario: estado.titular.id, status: 'RESGATADO', data: hojeIso(), saldo: estado.moedas };
    estado.resgates.unshift(resgate);
    return resgate;
  }],
  ['GET', /^\/prizes$/, (p) => estado.premios.filter((x) => p.params.get('todos') === 'true' || x.ativo)],
  ['POST', /^\/prizes$/, (_p, _x, c) => {
    const premio = { id: novoId('premio'), nome: c['nome'], descricao: c['descricao'] ?? '', preco: Number(c['preco']), ativo: c['ativo'] ?? true };
    estado.premios.push(premio);
    return premio;
  }],
  ['PUT', new RegExp(`^/prizes/${ID}$`), (_p, [id], c) => {
    const premio = exigir(estado.premios.find((x) => x.id === id));
    Object.assign(premio, { nome: c['nome'], descricao: c['descricao'] ?? '', preco: Number(c['preco']), ativo: c['ativo'] ?? premio.ativo });
    return premio;
  }],
  ['DELETE', new RegExp(`^/prizes/${ID}$`), (_p, [id]) => remover(estado.premios, id)],
];

function guardarImagem(c: Corpo): string {
  const id = novoId('arquivo');
  estado.imagens[id] = `data:${c['mimeType'] ?? 'image/jpeg'};base64,${c['imageBase64']}`;
  return id;
}

function salvarMetaDoMes(id: string | null, c: Corpo) {
  const existente = id ? exigir(estado.metasDoMes.find((m) => m.id === id), 'Meta não encontrada.') : null;
  const alvo = Number(c['alvo']);
  const atual = Number(c['atual'] ?? 0);
  const meta = { id: existente?.id ?? novoId('meta'), titulo: String(c['titulo']), alvo, atual, mes: hojeIso().slice(0, 7), concluida: atual >= alvo };
  if (existente) {
    Object.assign(existente, meta);
    return existente;
  }
  estado.metasDoMes.push(meta);
  return meta;
}

function salvarLugar(id: string | null, c: Corpo) {
  const existente = id ? exigir(estado.lugares.find((l) => l.id === id), 'Lugar não encontrado.') : null;
  const fotoAssetId = c['imageBase64'] ? guardarImagem(c) : (existente?.fotoAssetId ?? null);
  const lugar = {
    id: existente?.id ?? novoId('lugar'),
    nome: c['nome'],
    categoria: c['categoria'] ?? '',
    localizacao: c['localizacao'] ?? '',
    nota: Number(c['nota']),
    comentario: c['comentario'] ?? '',
    data: c['data'],
    marcacoes: c['marcacoes'] ?? [],
    fotoAssetId,
    temFoto: fotoAssetId !== null,
    valor: Number(c['valor'] ?? 0),
    usuario: existente?.usuario ?? estado.titular.id,
  };
  if (existente) {
    Object.assign(existente, lugar);
    return existente;
  }
  estado.lugares.push(lugar);
  return lugar;
}
