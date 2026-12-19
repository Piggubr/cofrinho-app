package com.piggu.identity.whatsapp;

import com.piggu.identity.config.DadosProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Lanca no financeiro pelas rotas de sempre, com o token curto da pessoa: o financeiro
 * aplica as regras de categoria, a familia e o historico como se viesse do app.
 */
@Component
class LancamentosNoFinanceiro {

    private final RestClient cliente;
    private final String url;

    LancamentosNoFinanceiro(RestClient.Builder builder, DadosProperties servicos) {
        this.cliente = builder.build();
        this.url = servicos.servicos().get("finance");
    }

    /**
     * @param idDoEnvio o mesmo id de novo nao lanca outra vez (a Meta reenvia o webhook)
     * @return a categoria em que o lancamento caiu
     */
    String lancar(String token, LeitorDeMensagem.Lancamento lancamento, LocalDate hoje, UUID idDoEnvio) {
        if (lancamento.tipo() == LeitorDeMensagem.Tipo.RECEITA) {
            Map<?, ?> receita = cliente.post().uri(url + "/api/incomes")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .body(Map.of("data", hoje.toString(), "descricao", lancamento.descricao(), "valor", lancamento.valor(),
                            "idDoEnvio", idDoEnvio))
                    .retrieve()
                    .body(Map.class);
            return receita == null ? "" : String.valueOf(receita.get("categoria"));
        }
        List<?> gastos = cliente.post().uri(url + "/api/expenses")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .body(Map.of("data", hoje.toString(), "origem", "WhatsApp", "idDoEnvio", idDoEnvio,
                        "itens", List.of(Map.of("item", lancamento.descricao(), "valor", lancamento.valor()))))
                .retrieve()
                .body(List.class);
        return gastos == null || gastos.isEmpty() ? "" : String.valueOf(((Map<?, ?>) gastos.get(0)).get("categoria"));
    }
}
