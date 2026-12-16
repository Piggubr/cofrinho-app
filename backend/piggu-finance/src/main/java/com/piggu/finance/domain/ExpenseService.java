package com.piggu.finance.domain;

import com.piggu.common.auditoria.TrilhaDeAuditoria;
import com.piggu.common.error.BusinessException;
import com.piggu.common.error.ForbiddenException;
import com.piggu.common.error.NotFoundException;
import com.piggu.common.security.CurrentUser;
import com.piggu.common.security.FamiliaAtual;
import com.piggu.common.web.Meses;
import com.piggu.common.web.Texto;
import com.piggu.finance.api.dto.ExpenseItemRequest;
import com.piggu.finance.api.dto.ExpenseResponse;
import com.piggu.finance.api.dto.SaveExpensesRequest;
import com.piggu.finance.api.dto.UpdateExpenseRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Limit;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Gastos: o centro do Piggu.
 *
 * <p>Porte de salvarGastos_, atualizarGasto_, excluirGasto_ e validarItens_.</p>
 */
@Service
public class ExpenseService {

    private static final String TIPO_PADRAO = "Variavel";
    private static final String ORIGEM_PADRAO = "Manual";
    private static final String ORIGEM_EXTRATO = "Extrato";

    private static final Logger log = LoggerFactory.getLogger(ExpenseService.class);

    private final ExpenseRepository repositorio;
    private final CategoryService categorias;
    private final ProductMemoryService memoriaDeProdutos;
    private final RegrasDeCategoria regras;
    private final PaymentAccountRepository contas;
    private final DivisaoDeGastos divisao;
    private final TrilhaDeAuditoria trilha;
    private final PessoasDaFamilia pessoas;
    private final JdbcTemplate jdbc;
    private final IncomeService receitas;

    public ExpenseService(ExpenseRepository repositorio,
                          CategoryService categorias,
                          ProductMemoryService memoriaDeProdutos,
                          RegrasDeCategoria regras,
                          PaymentAccountRepository contas,
                          DivisaoDeGastos divisao,
                          TrilhaDeAuditoria trilha,
                          JdbcTemplate jdbc,
                          PessoasDaFamilia pessoas,
                          IncomeService receitas) {
        this.repositorio = repositorio;
        this.categorias = categorias;
        this.memoriaDeProdutos = memoriaDeProdutos;
        this.regras = regras;
        this.contas = contas;
        this.divisao = divisao;
        this.trilha = trilha;
        this.jdbc = jdbc;
        this.pessoas = pessoas;
        this.receitas = receitas;
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> listar() {
        return repositorio.findAllByOrderByExpenseDateDescCreatedAtDesc().stream()
                .map(ExpenseResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> listarDoMes(String mes) {
        YearMonth referencia = Meses.ouAtual(mes);
        return repositorio.findByExpenseDateBetweenOrderByExpenseDateDescCreatedAtDesc(
                        referencia.atDay(1), referencia.atEndOfMonth()).stream()
                .map(ExpenseResponse::de)
                .toList();
    }

    /**
     * Grava um lancamento inteiro.
     *
     * <p>Tudo acontece em uma transacao: ou todos os itens do recibo entram, ou nenhum.
     * O Apps Script dependia de um LockService e de uma escrita em bloco para chegar
     * perto disso.</p>
     */
    @Transactional
    public List<ExpenseResponse> salvar(SaveExpensesRequest pedido, UUID usuarioId) {
        UUID reciboId = pedido.reciboId() == null ? UUID.randomUUID() : pedido.reciboId();
        String estabelecimento = Texto.limitar(pedido.estabelecimento(), 200);
        String origem = Texto.limitarOuPadrao(pedido.origem(), 30, ORIGEM_PADRAO);

        // A conta precisa ser da familia: o filtro do tenant faz o findById nao achar a dos outros.
        PaymentAccount conta = pedido.contaId() == null ? null : contas.findById(pedido.contaId())
                .orElseThrow(() -> new NotFoundException("Conta ou cartão não encontrado."));
        // Sem escolha, o gasto segue a conta: o cartao do casal compartilha o que passa nele.
        boolean compartilhado = pedido.compartilhado() != null ? pedido.compartilhado()
                : conta != null && conta.isShared();
        int parcelas = pedido.parcelas() == null ? 1 : pedido.parcelas();
        List<CategoryRule> regrasDaFamilia = regras.carregar();
        List<Expense> gastos = pedido.itens().stream()
                .flatMap(item -> montar(item, pedido.data(), reciboId, estabelecimento, origem, usuarioId,
                        regrasDaFamilia, parcelas, conta).stream())
                .toList();
        gastos.forEach(gasto -> {
            gasto.pagarCom(pedido.contaId());
            gasto.compartilhar(compartilhado);
        });

        List<Expense> salvos = repositorio.saveAll(gastos);
        if (pedido.dividirCom() != null) {
            List<UUID> comQuem = pedido.dividirCom().stream().filter(Objects::nonNull).distinct().toList();
            pessoas.exigirDaFamilia(comQuem);
            divisao.dividir(salvos, comQuem);
        }
        // ponytail: parcela nao entra na memoria de precos (o valor seria o da parcela, nao o do produto).
        if (parcelas == 1) {
            memoriaDeProdutos.registrar(salvos);
        }
        salvos.forEach(gasto -> trilha.criou("gasto", gasto.getId(), Resumos.gasto(gasto)));
        log.info("Gastos lancados: itens={} recibo={} origem={}", salvos.size(), reciboId, origem);

        return salvos.stream().map(ExpenseResponse::de).toList();
    }

    /**
     * Lancamento com o id do envio do app: o mesmo envio de novo (a resposta se perdeu no sinal
     * fraco) nao lanca nada e devolve os gastos da primeira vez. O id entra na transacao dos
     * gastos, entao um lancamento que falhou nao gasta o id; dois envios ao mesmo tempo esperam
     * um pelo outro na chave.
     */
    @Transactional
    public List<ExpenseResponse> umaVezSo(UUID idDoEnvio, UUID usuarioId, Supplier<List<ExpenseResponse>> lancar) {
        if (idDoEnvio == null) {
            return lancar.get();
        }
        UUID familia = FamiliaAtual.atual();
        if (jdbc.update("INSERT INTO expense_submissions (household_id, id, user_id) VALUES (?, ?, ?) ON CONFLICT DO NOTHING",
                familia, idDoEnvio, usuarioId) == 0) {
            List<UUID> ids = jdbc.queryForList("SELECT unnest(expense_ids) FROM expense_submissions WHERE household_id = ? AND id = ?",
                    UUID.class, familia, idDoEnvio);
            Map<UUID, Expense> gravados = repositorio.findAllById(ids).stream()
                    .collect(Collectors.toMap(Expense::getId, Function.identity()));
            log.info("Envio repetido: id={} gastos={}", idDoEnvio, gravados.size());
            return ids.stream().map(gravados::get).filter(Objects::nonNull).map(ExpenseResponse::de).toList();
        }
        List<ExpenseResponse> salvos = lancar.get();
        jdbc.update("UPDATE expense_submissions SET expense_ids = ? WHERE household_id = ? AND id = ?",
                salvos.stream().map(ExpenseResponse::id).toArray(UUID[]::new), familia, idDoEnvio);
        return salvos;
    }

    /** Busca global: ate 20 gastos cujo item ou estabelecimento contem o termo. */
    @Transactional(readOnly = true)
    public List<ExpenseResponse> buscar(String termo) {
        // % e _ sao curingas do LIKE: fora da busca, o termo e procurado como texto.
        String limpo = termo.trim().toLowerCase(Locale.ROOT).replaceAll("[%_\\\\]", "");
        if (limpo.length() < 2) {
            return List.of();
        }
        return repositorio.buscar("%" + limpo + "%", Limit.of(20)).stream().map(ExpenseResponse::de).toList();
    }

    /** Linha do extrato com a categoria que ela vai receber e se ja foi importada antes. */
    public record LinhaDaPrevia(LocalDate data, String descricao, BigDecimal valor, String idExterno,
                                String categoria, boolean jaImportada) {
    }

    /** Le o extrato e mostra o que entraria, sem gravar nada. */
    @Transactional(readOnly = true)
    public List<LinhaDaPrevia> previaDoExtrato(String conteudo) {
        return previaDoExtrato(conteudo, null);
    }

    /** @param contaId com ela, "ja importada" e so o que entrou nesta conta; sem ela, em qualquer conta */
    @Transactional(readOnly = true)
    public List<LinhaDaPrevia> previaDoExtrato(String conteudo, UUID contaId) {
        return previa(LeitorDeExtrato.ler(conteudo), contaId);
    }

    /**
     * Mesma previa para linhas que ja chegam separadas, como os debitos que o servico de
     * bancos le da Pluggy: categoria pelas regras e marca do que ja foi importado.
     */
    @Transactional(readOnly = true)
    public List<LinhaDaPrevia> previa(List<LeitorDeExtrato.Linha> linhas) {
        return previa(linhas, null);
    }

    /** @param contaId com ela, "ja importada" e so o que entrou nesta conta (D-177) */
    @Transactional(readOnly = true)
    public List<LinhaDaPrevia> previa(List<LeitorDeExtrato.Linha> linhas, UUID contaId) {
        List<String> ids = linhas.stream().map(LeitorDeExtrato.Linha::idExterno).toList();
        Set<String> jaImportadas = new HashSet<>(contaId == null ? repositorio.idsExternosJaImportados(ids)
                : repositorio.idsExternosJaImportadosNaConta(ids, contaId));
        List<CategoryRule> regrasDaFamilia = regras.carregar();
        // Linha de valor zero (tarifa estornada, ajuste) nao e gasto: sai da previa sem derrubar o extrato.
        return linhas.stream().filter(l -> l.valor().signum() > 0).map(l -> new LinhaDaPrevia(l.data(), l.descricao(), l.valor(), l.idExterno(),
                categoriaDe(new ExpenseItemRequest(l.descricao(), null, l.valor(), null), "", ORIGEM_EXTRATO,
                        regrasDaFamilia),
                jaImportadas.contains(l.idExterno()))).toList();
    }

    /**
     * Grava as linhas escolhidas na previa. As ja importadas na mesma conta (pelo id externo)
     * sao puladas; a mesma linha em outro cartao entra.
     *
     * @return quantas entraram
     */
    @Transactional
    public int importar(List<LinhaImportada> linhas, UUID contaId, UUID usuarioId) {
        PaymentAccount conta = contaId == null ? null : contas.findById(contaId)
                .orElseThrow(() -> new NotFoundException("Conta ou cartão não encontrado."));
        boolean compartilhado = conta != null && conta.isShared();
        List<CategoryRule> regrasDaFamilia = regras.carregar();
        for (LinhaImportada l : linhas) {
            if ((l.parcelaNumero() == null) != (l.parcelaTotal() == null)
                    || l.parcelaNumero() != null && l.parcelaNumero() > l.parcelaTotal()) {
                throw new BusinessException("Informe a parcela e o total de parcelas juntos.", HttpStatus.BAD_REQUEST);
            }
            // As parcelas seguintes ganham ":n" no id externo, que cabe em 120.
            if (l.parcelaNumero() != null && l.idExterno().length() > 116) {
                throw new BusinessException("Identificador da linha grande demais.", HttpStatus.BAD_REQUEST);
            }
        }
        // Ids das linhas e das parcelas seguintes ("id:n"): a parcela que ja existe nao duplica.
        List<String> ids = linhas.stream()
                .flatMap(l -> l.parcelaNumero() == null ? Stream.of(l.idExterno())
                        : Stream.concat(Stream.of(l.idExterno()), IntStream.rangeClosed(l.parcelaNumero() + 1,
                                l.parcelaTotal()).mapToObj(p -> l.idExterno() + ":" + p)))
                .toList();
        // Por conta, como na previa: o mesmo id em outro cartao e outro gasto.
        Set<String> jaImportadas = new HashSet<>(contaId == null ? repositorio.idsExternosJaImportadosSemConta(ids)
                : repositorio.idsExternosJaImportadosNaConta(ids, contaId));
        UUID lote = UUID.randomUUID();
        List<LinhaImportada> novas = linhas.stream()
                .filter(l -> l.valor().signum() > 0 && jaImportadas.add(l.idExterno())).toList();
        List<Expense> gastos = novas.stream().flatMap(l -> {
            ExpenseItemRequest item = new ExpenseItemRequest(l.descricao(), l.categoria(), l.valor(), null);
            // A categoria escolhida na previa vale como escolha manual.
            String origem = Texto.vazio(l.categoria()) ? ORIGEM_EXTRATO : ORIGEM_PADRAO;
            String categoria = categoriaDe(item, "", origem, regrasDaFamilia);
            // Parcela n/m da fatura: grava ela e as seguintes ate m, uma por fatura, no mesmo lote.
            int n = l.parcelaNumero() == null ? 1 : l.parcelaNumero();
            int m = l.parcelaTotal() == null ? 1 : l.parcelaTotal();
            return IntStream.rangeClosed(0, m - n)
                    .filter(k -> k == 0 || !jaImportadas.contains(l.idExterno() + ":" + (n + k))).mapToObj(k -> {
                Expense gasto = new Expense(dataDaParcela(l.data(), n - 1 + k, conta), lote, "",
                        Texto.limitar(l.descricao(), 200), categoria, l.valor(), TIPO_PADRAO, ORIGEM_EXTRATO,
                        usuarioId);
                if (l.parcelaNumero() != null) {
                    gasto.parcela(n + k, m);
                }
                gasto.importadoDe(k == 0 ? l.idExterno() : l.idExterno() + ":" + (n + k));
                gasto.pagarCom(contaId);
                gasto.compartilhar(compartilhado);
                return gasto;
            });
        }).toList();
        List<Expense> salvos = repositorio.saveAll(gastos);
        // Como no lancamento manual: parcela nao entra na memoria de precos.
        memoriaDeProdutos.registrar(salvos.stream().filter(g -> g.getInstallmentCount() == null).toList());
        if (!gastos.isEmpty()) {
            trilha.registrar(TrilhaDeAuditoria.Acao.IMPORTOU, "gasto", lote, null,
                    gastos.size() + " gastos do extrato");
        }
        log.info("Extrato importado: linhas={} novas={} gastos={}", linhas.size(), novas.size(), gastos.size());
        return novas.size();
    }

    /** @param parcelaNumero com {@code parcelaTotal}, grava esta parcela e as seguintes; nulos, a vista */
    public record LinhaImportada(LocalDate data, String descricao, BigDecimal valor, String idExterno,
                                 String categoria, Integer parcelaNumero, Integer parcelaTotal) {
    }

    /** Gastos em CSV (separador ;), do mes ou de tudo; abre no Excel e no Google Planilhas. */
    @Transactional(readOnly = true)
    public String exportarCsv(String mes) {
        List<Expense> gastos = Texto.vazio(mes)
                ? repositorio.findAllByOrderByExpenseDateDescCreatedAtDesc()
                : repositorio.findByExpenseDateBetweenOrderByExpenseDateDescCreatedAtDesc(
                        Meses.ouAtual(mes).atDay(1), Meses.ouAtual(mes).atEndOfMonth());
        StringBuilder csv = new StringBuilder("data;item;categoria;valor;estabelecimento;origem\n");
        for (Expense g : gastos) {
            csv.append(g.getExpenseDate()).append(';')
                    .append(celulaCsv(g.getItem())).append(';')
                    .append(celulaCsv(g.getCategory())).append(';')
                    .append(g.getAmount().toPlainString().replace('.', ',')).append(';')
                    .append(celulaCsv(g.getMerchant())).append(';')
                    .append(celulaCsv(g.getSource())).append('\n');
        }
        return csv.toString();
    }

    /**
     * Celula segura: aspas escapadas e, contra injecao de formula na planilha, um apostrofo
     * antes de =, +, - e @.
     */
    static String celulaCsv(String valor) {
        String texto = valor == null ? "" : valor;
        if (!texto.isEmpty() && "=+-@\t\r".indexOf(texto.charAt(0)) >= 0) {
            texto = "'" + texto;
        }
        return "\"" + texto.replace("\"", "\"\"") + "\"";
    }

    @Transactional
    public ExpenseResponse atualizar(UUID id, UpdateExpenseRequest pedido, CurrentUser usuario) {
        Expense gasto = buscar(id);
        boolean dono = usuario.podeGerenciar(gasto.getUserId());
        // Compartilhado, os dois editam; so quem lancou apaga ou volta para "so meu".
        if (!dono && !gasto.isShared()) {
            throw new ForbiddenException("Só quem lançou o gasto pode mudar ou apagar.");
        }
        if (pedido.compartilhado() != null && pedido.compartilhado() != gasto.isShared()) {
            if (!dono) {
                throw new ForbiddenException("Só quem lançou o gasto decide se ele é compartilhado.");
            }
            gasto.compartilhar(pedido.compartilhado());
        }
        String antes = Resumos.gasto(gasto);
        boolean valorMudou = gasto.getAmount().compareTo(pedido.valor()) != 0;
        gasto.editar(
                Texto.limitar(pedido.item(), 200),
                categorias.normalizar(pedido.categoria()),
                pedido.valor()
        );
        if (pedido.data() != null) {
            gasto.mudarData(pedido.data());
        }
        if (valorMudou) {
            divisao.redividir(gasto);
        }
        log.info("Gasto editado: id={}", id);
        Expense salvo = repositorio.save(gasto);
        trilha.editou("gasto", id, antes, Resumos.gasto(salvo));
        return ExpenseResponse.de(salvo);
    }

    /** @param eAsProximas na parcela, apaga tambem as parcelas seguintes do mesmo item */
    @Transactional
    public void excluir(UUID id, CurrentUser usuario, boolean eAsProximas) {
        Expense gasto = paraMudar(id, usuario);
        List<Expense> apagar = !eAsProximas || gasto.getInstallmentCount() == null ? List.of(gasto)
                : repositorio.findByReceiptIdAndItemAndInstallmentCount(gasto.getReceiptId(), gasto.getItem(),
                                gasto.getInstallmentCount()).stream()
                        .filter(p -> p.getInstallmentNumber() >= gasto.getInstallmentNumber())
                        // O recibo vem do app: so as parcelas de quem lancou esta, nunca as de outro
                        // com o mesmo recibo que o filtro da familia tambem mostra.
                        .filter(p -> p.getUserId().equals(gasto.getUserId()))
                        .toList();
        repositorio.deleteAll(apagar);
        apagar.forEach(p -> trilha.apagou("gasto", p.getId(), Resumos.gasto(p)));
        log.info("Gasto apagado: id={} parcelas={}", id, apagar.size());
    }

    /**
     * Gasto lancado por engano no lugar de receita: vira receita com a mesma data, descricao,
     * valor e compartilhamento, tudo numa transacao so (D-199). Parcelado nao vira: cada
     * parcela e um gasto, e a receita nao tem parcelas.
     */
    @Transactional
    public Income virarReceita(UUID id, CurrentUser usuario) {
        Expense gasto = paraMudar(id, usuario);
        if (gasto.getInstallmentCount() != null) {
            throw new BusinessException("Gasto parcelado não vira receita. Apague as parcelas e lance a receita.");
        }
        Income receita = receitas.criar(gasto.getExpenseDate(), gasto.getItem(), gasto.getCategory(),
                gasto.getAmount(), gasto.getUserId(), gasto.isShared());
        repositorio.delete(gasto);
        trilha.apagou("gasto", id, Resumos.gasto(gasto));
        log.info("Gasto virou receita: gasto={} receita={}", id, receita.getId());
        return receita;
    }

    /** Remocao silenciosa, usada quando uma nota vinculada e apagada. */
    @Transactional
    public void excluirSeExistir(UUID id) {
        if (id != null) {
            repositorio.findById(id).ifPresent(gasto -> {
                repositorio.delete(gasto);
                trilha.apagou("gasto", id, Resumos.gasto(gasto));
            });
        }
    }

    private Expense buscar(UUID id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new NotFoundException("Gasto não encontrado."));
    }

    /** Gasto dividido ou compartilhado aparece para os outros, mas so quem lancou apaga. */
    private Expense paraMudar(UUID id, CurrentUser usuario) {
        Expense gasto = buscar(id);
        if (!usuario.podeGerenciar(gasto.getUserId())) {
            throw new ForbiddenException("Só quem lançou o gasto pode mudar ou apagar.");
        }
        return gasto;
    }


    /**
     * Categoria escolhida a mao no lancamento manual e respeitada. Sem escolha, ou vinda da
     * leitura de nota, valem as regras da familia; sem regra e sem categoria, a da ultima compra
     * do mesmo produto.
     */
    private String categoriaDe(ExpenseItemRequest item, String estabelecimento, String origem,
                               List<CategoryRule> regrasDaFamilia) {
        // A conta fixa lanca com a categoria que o dono escolheu; no job, sem token, as regras
        // carregadas seriam as de toda a familia.
        boolean escolhidaAMao = (ORIGEM_PADRAO.equals(origem) || ContasFixasService.ORIGEM.equals(origem))
                && !Texto.vazio(item.categoria());
        if (escolhidaAMao) {
            return categorias.normalizar(item.categoria());
        }
        Optional<String> automatica = RegrasDeCategoria.porRegra(regrasDaFamilia, item.item(), estabelecimento);
        if (automatica.isEmpty() && Texto.vazio(item.categoria())) {
            automatica = regras.daMemoria(item.item());
        }
        return categorias.normalizar(automatica.orElse(item.categoria()));
    }

    /** Um item vira uma linha; parcelado, uma linha por mes com o valor dividido (o centavo que sobra vai na ultima). */
    private List<Expense> montar(ExpenseItemRequest item, LocalDate data, UUID reciboId,
                                 String estabelecimento, String origem, UUID usuarioId,
                                 List<CategoryRule> regrasDaFamilia, int parcelas, PaymentAccount conta) {
        if ((item.moedaOriginal() == null) != (item.valorOriginal() == null)) {
            throw new BusinessException("Informe a moeda e o valor original juntos.");
        }
        String categoria = categoriaDe(item, estabelecimento, origem, regrasDaFamilia);
        BigDecimal parcela = item.valor().divide(BigDecimal.valueOf(parcelas), 2, RoundingMode.DOWN);
        if (parcelas > 1 && parcela.signum() == 0) {
            throw new BusinessException("O valor é pequeno demais para " + parcelas + " parcelas.");
        }
        BigDecimal ultima = item.valor().subtract(parcela.multiply(BigDecimal.valueOf(parcelas - 1L)));
        if (parcelas > 1 && item.valorOriginal() != null
                && item.valorOriginal().divide(BigDecimal.valueOf(parcelas), 2, RoundingMode.DOWN).signum() == 0) {
            throw new BusinessException("O valor original é pequeno demais para " + parcelas + " parcelas.");
        }
        return IntStream.range(0, parcelas).mapToObj(i -> {
            Expense gasto = new Expense(
                    dataDaParcela(data, i, conta),
                    reciboId,
                    estabelecimento,
                    Texto.limitar(item.item(), 200),
                    categoria,
                    i == parcelas - 1 ? ultima : parcela,
                    Texto.limitarOuPadrao(item.tipo(), 30, TIPO_PADRAO),
                    origem,
                    usuarioId
            );
            if (parcelas > 1) {
                gasto.parcela(i + 1, parcelas);
            }
            if (item.moedaOriginal() != null) {
                // ponytail: o original tambem e dividido pelas parcelas, com o centavo na ultima.
                BigDecimal original = item.valorOriginal().divide(BigDecimal.valueOf(parcelas), 2, RoundingMode.DOWN);
                gasto.valorOriginal(item.moedaOriginal(), i == parcelas - 1
                        ? item.valorOriginal().subtract(original.multiply(BigDecimal.valueOf(parcelas - 1L)))
                        : original);
            }
            return gasto;
        }).toList();
    }

    /**
     * Um mes depois da anterior; no cartao, dentro da fatura seguinte. Com fechamento no dia 29,
     * 28/01 mais um mes cai no fechamento de fevereiro e pularia para a fatura de marco.
     */
    private static LocalDate dataDaParcela(LocalDate data, int i, PaymentAccount conta) {
        LocalDate dia = data.plusMonths(i);
        if (conta == null || conta.getKind() != PaymentAccount.Tipo.CARTAO || conta.getClosingDay() == null
                || conta.getDueDay() == null) {
            return dia;
        }
        // So passa do fim da fatura, nunca fica antes do inicio.
        LocalDate ultimaCompra = ContasECartoes.periodo(conta.getClosingDay(), conta.getDueDay(),
                ContasECartoes.mesDaFaturaAberta(conta.getClosingDay(), data).plusMonths(i)).ultimaCompra();
        return dia.isAfter(ultimaCompra) ? ultimaCompra : dia;
    }
}
