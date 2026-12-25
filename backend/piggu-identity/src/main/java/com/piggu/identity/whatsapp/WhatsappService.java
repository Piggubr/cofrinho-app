package com.piggu.identity.whatsapp;

import com.piggu.common.error.ForbiddenException;
import com.piggu.common.error.NotFoundException;
import com.piggu.common.security.PigguRole;
import com.piggu.common.web.Meses;
import com.piggu.identity.avisos.CanalWhatsApp;
import com.piggu.identity.domain.FamiliaService;
import com.piggu.identity.domain.TokenService;
import com.piggu.identity.domain.UserAccount;
import com.piggu.identity.domain.UserAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.text.NumberFormat;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Currency;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lancar pelo WhatsApp (D-206).
 *
 * <p>Ligar: o app pede um codigo e abre o WhatsApp com "PIGGU codigo" pronto para o numero do
 * Piggu; quando a mensagem chega, o numero de quem mandou (que a Meta ja provou) fica na
 * conta. Depois, cada mensagem com valor vira gasto ou receita no financeiro, com o token
 * curto da pessoa, e a resposta confirma o que entrou.</p>
 */
@Service
public class WhatsappService {

    private static final Logger log = LoggerFactory.getLogger(WhatsappService.class);

    static final Duration VALIDADE_DO_CODIGO = Duration.ofMinutes(15);
    private static final String LETRAS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final Pattern LIGAR = Pattern.compile("(?i)^\\s*piggu\\s+([a-z0-9]{6})\\s*$");
    private static final Pattern PARAR = Pattern.compile("(?i)^\\s*(parar|sair|desligar)\\s*$");
    private static final Locale BRASIL = Locale.forLanguageTag("pt-BR");

    static final String AJUDA = """
            Me mande o gasto ou a receita numa mensagem, por exemplo:
            • gastei 35,90 no uber
            • mercado 120
            • recebi 2500 de salário
            Entra com a data de hoje. Para desligar, mande PARAR.""";

    /** @param link abre o WhatsApp com a mensagem pronta para o numero do Piggu */
    public record CodigoDoWhatsapp(String codigo, String link, Instant validoAte) {
    }

    private final UserAccountRepository usuarios;
    private final FamiliaService familias;
    private final TokenService tokens;
    private final CanalWhatsApp whatsapp;
    private final LancamentosNoFinanceiro financeiro;
    private final SecureRandom sorteio = new SecureRandom();
    private final Clock relogio = Clock.system(Meses.BRASILIA);

    public WhatsappService(UserAccountRepository usuarios, FamiliaService familias, TokenService tokens,
                           CanalWhatsApp whatsapp, LancamentosNoFinanceiro financeiro) {
        this.usuarios = usuarios;
        this.familias = familias;
        this.tokens = tokens;
        this.whatsapp = whatsapp;
        this.financeiro = financeiro;
    }

    public CodigoDoWhatsapp gerarCodigo(UUID contaId) {
        if (!whatsapp.ligado()) {
            throw new NotFoundException("O WhatsApp ainda não está ligado nesta instalação.");
        }
        UserAccount conta = usuarios.findById(contaId).orElseThrow(() -> new NotFoundException("Conta não encontrada."));
        if (conta.getRole() == PigguRole.MEMBRO) {
            throw new ForbiddenException("Quem é membro da família não lança no financeiro.");
        }
        StringBuilder codigo = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            codigo.append(LETRAS.charAt(sorteio.nextInt(LETRAS.length())));
        }
        Instant validoAte = Instant.now(relogio).plus(VALIDADE_DO_CODIGO);
        conta.pedirCodigoDoWhatsapp(codigo.toString(), validoAte);
        usuarios.save(conta);
        String texto = URLEncoder.encode("PIGGU " + codigo, StandardCharsets.UTF_8).replace("+", "%20");
        return new CodigoDoWhatsapp(codigo.toString(), "https://wa.me/" + whatsapp.numero() + "?text=" + texto,
                validoAte);
    }

    public void desligar(UUID contaId) {
        usuarios.findById(contaId).ifPresent(conta -> {
            conta.desligarWhatsapp();
            usuarios.save(conta);
        });
    }

    /** Corpo do webhook da Meta; status de entrega e outros eventos sao ignorados. */
    // shortcut: trata dentro do webhook (a Meta espera ate ~20 s); com volume, mandar para uma fila.
    public void receber(JsonNode aviso) {
        for (JsonNode entrada : aviso.path("entry")) {
            for (JsonNode mudanca : entrada.path("changes")) {
                for (JsonNode mensagem : mudanca.path("value").path("messages")) {
                    tratar(mensagem);
                }
            }
        }
    }

    private void tratar(JsonNode mensagem) {
        String de = mensagem.path("from").asString("");
        if (de.isBlank()) {
            return;
        }
        String resposta;
        try {
            resposta = responderA(de, mensagem);
        } catch (RuntimeException erro) {
            log.warn("Mensagem do WhatsApp nao lancada: {}", erro.getMessage());
            resposta = "Não consegui anotar agora. Tente de novo daqui a pouco ou lance pelo app.";
        }
        whatsapp.responder(de, resposta);
    }

    String responderA(String de, JsonNode mensagem) {
        if (!"text".equals(mensagem.path("type").asString(""))) {
            return "Por enquanto só entendo texto.\n\n" + AJUDA;
        }
        String texto = mensagem.path("text").path("body").asString("");
        Matcher ligar = LIGAR.matcher(texto);
        if (ligar.matches()) {
            return ligar(de, ligar.group(1).toUpperCase(Locale.ROOT));
        }
        Optional<UserAccount> dono = usuarios.findByWhatsappAndActiveTrue(de);
        if (dono.isEmpty()) {
            return "Oi! Este número ainda não está ligado a uma conta do Piggu. No app, vá em Perfil > "
                    + "Avisos > WhatsApp.";
        }
        UserAccount conta = dono.get();
        if (PARAR.matcher(texto).matches()) {
            conta.desligarWhatsapp();
            usuarios.save(conta);
            return "Pronto, desliguei. Você não recebe mais avisos por aqui. Para voltar, ligue no app.";
        }
        Optional<LeitorDeMensagem.Lancamento> lido = LeitorDeMensagem.ler(texto);
        if (lido.isEmpty()) {
            return AJUDA;
        }
        LeitorDeMensagem.Lancamento lancamento = lido.get();
        // O id da mensagem na Meta vira o id do envio: o webhook repetido nao lanca duas vezes.
        UUID idDoEnvio = UUID.nameUUIDFromBytes(("whatsapp:" + mensagem.path("id").asString(""))
                .getBytes(StandardCharsets.UTF_8));
        String categoria = financeiro.lancar(tokens.gerarTokenInterno(conta, familias.daConta(conta)), lancamento,
                LocalDate.now(relogio), idDoEnvio);
        String tipo = lancamento.tipo() == LeitorDeMensagem.Tipo.RECEITA ? "Receita" : "Gasto";
        return "Anotado ✅ " + tipo + " de " + dinheiro(lancamento.valor(), conta.getCurrency()) + " · "
                + lancamento.descricao() + (categoria.isBlank() ? "" : " (" + categoria + ")")
                + "\nPara mudar, abra o Piggu.";
    }

    private String ligar(String de, String codigo) {
        Optional<UserAccount> achada = usuarios.findByWhatsappCodeAndWhatsappCodeExpiresAtAfter(codigo,
                Instant.now(relogio));
        if (achada.isEmpty()) {
            return "Esse código não vale mais. Gere outro no app, em Perfil > Avisos > WhatsApp.";
        }
        // Um numero, uma conta: quem ligou o mesmo numero antes perde a ligacao.
        usuarios.findByWhatsapp(de).ifPresent(anterior -> {
            anterior.desligarWhatsapp();
            usuarios.saveAndFlush(anterior);
        });
        UserAccount conta = achada.get();
        conta.ligarWhatsapp(de);
        usuarios.save(conta);
        log.info("WhatsApp ligado: conta={}", conta.getId());
        return "Pronto, seu WhatsApp está ligado ao Piggu! Os avisos do dia passam a chegar aqui também.\n\n"
                + AJUDA;
    }

    private static String dinheiro(BigDecimal valor, String moeda) {
        NumberFormat formato = NumberFormat.getCurrencyInstance(BRASIL);
        try {
            formato.setCurrency(Currency.getInstance(moeda));
        } catch (RuntimeException moedaDesconhecida) {
            // Fica no real.
        }
        return formato.format(valor);
    }
}
