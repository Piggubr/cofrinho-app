package com.piggu.finance.domain;

import com.piggu.common.security.DonoAtual;
import com.piggu.common.security.VisaoAtual;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

import org.hibernate.annotations.TenantId;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * Um item de gasto — uma linha da aba "Gastos".
 *
 * <p>Cada item de um recibo vira um registro proprio; {@code receiptId} e' o que
 * mantem juntos os itens lidos da mesma foto.</p>
 */
@FilterDef(name = DonoAtual.FILTRO, autoEnabled = true, applyToLoadByKey = true, parameters = {
        @ParamDef(name = DonoAtual.TODOS, type = Boolean.class, resolver = DonoAtual.Todos.class),
        @ParamDef(name = DonoAtual.VISIVEIS, type = String.class, resolver = DonoAtual.Visiveis.class),
        @ParamDef(name = DonoAtual.SEM_DONO, type = Boolean.class, resolver = DonoAtual.SemDono.class),
        @ParamDef(name = DonoAtual.EU, type = String.class, resolver = DonoAtual.Eu.class)})
@FilterDef(name = VisaoAtual.FILTRO, autoEnabled = true, parameters = {
        @ParamDef(name = VisaoAtual.MODO, type = String.class, resolver = VisaoAtual.Modo.class),
        @ParamDef(name = VisaoAtual.EU, type = String.class, resolver = DonoAtual.Eu.class)})
@Filter(name = DonoAtual.FILTRO, condition = Expense.VISIVEL, deduceAliasInjectionPoints = false)
@Filter(name = VisaoAtual.FILTRO, condition = VisaoAtual.CONDICAO, deduceAliasInjectionPoints = false)
@Entity
@Table(name = "expenses")
public class Expense {

    /** O de quem a pessoa ve (DonoAtual), o compartilhado e o gasto dividido com ela. */
    static final String VISIVEL = "(:todos OR {alias}.shared OR {alias}.user_id = ANY(CAST(:visiveis AS uuid[]))"
            + " OR ({alias}.user_id IS NULL AND :semDono)"
            + " OR {alias}.id IN (SELECT s.expense_id FROM expense_shares s"
            + " WHERE s.member_id = ANY(CAST(:visiveis AS uuid[]))))";

    /** Familia dona do registro: o Hibernate filtra as consultas e preenche ao gravar (ver FamiliaAtual). */
    @TenantId
    @Column(name = "household_id", nullable = false, updatable = false)
    private UUID householdId;

    @Id
    private UUID id;

    @Column(name = "expense_date", nullable = false)
    private LocalDate expenseDate;

    @Column(name = "receipt_id", nullable = false)
    private UUID receiptId;

    @Column(nullable = false, length = 200)
    private String merchant = "";

    @Column(nullable = false, length = 200)
    private String item;

    @Column(nullable = false, length = 50)
    private String category;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 30)
    private String kind = "Variavel";

    @Column(nullable = false, length = 30)
    private String source = "Manual";

    /** Compartilhado com a familia: aparece para todos da casa, nao so para quem lancou. */
    @Column(nullable = false)
    private boolean shared;

    @Column(name = "user_id")
    private UUID userId;

    /** Conta ou cartao que pagou; nulo quando nao foi informado. */
    @Column(name = "account_id")
    private UUID accountId;

    /** Parcela N de M; nulos quando o gasto e a vista. */
    @Column(name = "installment_number")
    private Short installmentNumber;

    @Column(name = "installment_count")
    private Short installmentCount;

    /** Gasto feito em outra moeda: o valor acima ja vem convertido; aqui fica o original. */
    @Column(name = "original_currency", length = 3)
    private String originalCurrency;

    @Column(name = "original_amount", precision = 12, scale = 2)
    private BigDecimal originalAmount;

    /** Id do lancamento no extrato importado; evita importar o mesmo duas vezes. */
    @Column(name = "external_id", length = 120)
    private String externalId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Expense() {
    }

    public Expense(LocalDate expenseDate, UUID receiptId, String merchant, String item,
                   String category, BigDecimal amount, String kind, String source, UUID userId) {
        this.id = UUID.randomUUID();
        this.expenseDate = expenseDate;
        this.receiptId = receiptId;
        this.merchant = merchant;
        this.item = item;
        this.category = category;
        this.amount = amount;
        this.kind = kind;
        this.source = source;
        this.userId = userId;
    }

    @PrePersist
    void aoCriar() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        // O Postgres guarda microssegundos: sem cortar, a resposta do POST difere da que o banco devolve depois.
        createdAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
    }

    /** Edicao pela tela de gastos: so nome, categoria e valor mudam, como no Apps Script. */
    public void editar(String item, String category, BigDecimal amount) {
        this.item = item;
        this.category = category;
        this.amount = amount;
    }

    public void mudarData(LocalDate expenseDate) {
        this.expenseDate = expenseDate;
    }

    public void pagarCom(UUID accountId) {
        this.accountId = accountId;
    }

    public void parcela(int numero, int total) {
        this.installmentNumber = (short) numero;
        this.installmentCount = (short) total;
    }

    public void valorOriginal(String moeda, BigDecimal valor) {
        this.originalCurrency = moeda;
        this.originalAmount = valor;
    }

    public void importadoDe(String externalId) {
        this.externalId = externalId;
    }

    public String getOriginalCurrency() {
        return originalCurrency;
    }

    public BigDecimal getOriginalAmount() {
        return originalAmount;
    }

    public UUID getAccountId() {
        return accountId;
    }

    public String getExternalId() {
        return externalId;
    }

    public Short getInstallmentNumber() {
        return installmentNumber;
    }

    public Short getInstallmentCount() {
        return installmentCount;
    }

    public UUID getId() {
        return id;
    }

    public LocalDate getExpenseDate() {
        return expenseDate;
    }

    public UUID getReceiptId() {
        return receiptId;
    }

    public String getMerchant() {
        return merchant;
    }

    public String getItem() {
        return item;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getKind() {
        return kind;
    }

    public String getSource() {
        return source;
    }

    public UUID getUserId() {
        return userId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    /** So quem lancou decide; quem chama confere ({@code CurrentUser#podeGerenciar}). */
    public void compartilhar(boolean compartilhado) {
        this.shared = compartilhado;
    }

    public boolean isShared() {
        return shared;
    }
}
