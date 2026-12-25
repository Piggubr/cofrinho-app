package com.piggu.identity.whatsapp;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Le um lancamento escrito no WhatsApp: "gastei 35,90 no uber", "mercado 120", "recebi 2.500
 * de salario". O primeiro numero e o valor; "recebi", "ganhei", "salario" e parecidos fazem
 * receita; o resto do texto, sem as palavras de ligacao, vira a descricao.
 *
 * <p>shortcut: so regras fixas, sem IA. Data, parcelas e cartao ficam de fora (lanca hoje, a
 * vista, sem conta); se as pessoas escreverem mais do que isso, trocar pelo Gemini com
 * ferramenta de lancar.</p>
 */
final class LeitorDeMensagem {

    enum Tipo { GASTO, RECEITA }

    record Lancamento(Tipo tipo, BigDecimal valor, String descricao) {
    }

    /** 1.234,56 · 1234,56 · 1234.56 · 35 · R$ 35 */
    private static final Pattern VALOR = Pattern.compile(
            "(?i)(?:r\\$\\s*)?(\\d{1,3}(?:\\.\\d{3})+(?:,\\d{1,2})?|\\d+(?:[.,]\\d{1,2})?)(?:\\s*reais)?");

    private static final Set<String> DE_RECEITA = Set.of("recebi", "receita", "ganhei", "salario", "entrou",
            "entrada", "pix recebido", "renda");

    private static final Set<String> DE_LIGACAO = Set.of("gastei", "paguei", "comprei", "gasto", "recebi",
            "ganhei", "receita", "entrou", "de", "do", "da", "no", "na", "em", "com", "pra", "para", "o", "a",
            "um", "uma", "foi", "-", "+");

    private LeitorDeMensagem() {
    }

    static Optional<Lancamento> ler(String texto) {
        if (texto == null) {
            return Optional.empty();
        }
        Matcher achado = VALOR.matcher(texto);
        if (!achado.find()) {
            return Optional.empty();
        }
        BigDecimal valor = valor(achado.group(1));
        if (valor.signum() <= 0) {
            return Optional.empty();
        }
        String resto = (texto.substring(0, achado.start()) + " " + texto.substring(achado.end())).strip();
        String semAcento = semAcento(texto.toLowerCase());
        Tipo tipo = DE_RECEITA.stream().anyMatch(semAcento::contains) ? Tipo.RECEITA : Tipo.GASTO;
        return Optional.of(new Lancamento(tipo, valor, descricao(resto, tipo)));
    }

    private static BigDecimal valor(String bruto) {
        if (bruto.contains(",")) {
            return new BigDecimal(bruto.replace(".", "").replace(',', '.'));
        }
        // "1.500" e mil e quinhentos; "15.50" e quinze e cinquenta.
        return new BigDecimal(bruto.matches("\\d{1,3}(\\.\\d{3})+") ? bruto.replace(".", "") : bruto);
    }

    private static String descricao(String resto, Tipo tipo) {
        StringBuilder descricao = new StringBuilder();
        for (String palavra : resto.split("\\s+")) {
            if (!palavra.isBlank() && !DE_LIGACAO.contains(semAcento(palavra.toLowerCase()))) {
                descricao.append(descricao.isEmpty() ? "" : " ").append(palavra);
            }
        }
        if (descricao.isEmpty()) {
            return tipo == Tipo.RECEITA ? "Receita pelo WhatsApp" : "Gasto pelo WhatsApp";
        }
        String texto = descricao.toString();
        return Character.toUpperCase(texto.charAt(0)) + texto.substring(1, Math.min(texto.length(), 200));
    }

    private static String semAcento(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }
}
