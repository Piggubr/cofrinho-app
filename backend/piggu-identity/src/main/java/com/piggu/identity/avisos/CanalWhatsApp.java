package com.piggu.identity.avisos;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

/**
 * WhatsApp pela Cloud API da Meta (D-206).
 *
 * <p>Duas formas de mandar: texto livre, so como resposta (a Meta deixa ate 24 h depois da
 * ultima mensagem da pessoa), e o modelo aprovado dos avisos, que pode sair a qualquer hora.</p>
 */
@Component
public class CanalWhatsApp {

    private static final Logger log = LoggerFactory.getLogger(CanalWhatsApp.class);

    /** A Meta recusa variavel de modelo com quebra de linha ou acima de 1024 caracteres. */
    static final int MAXIMO_DA_VARIAVEL = 1000;

    private final RestClient cliente;
    private final AvisosProperties.Whatsapp config;

    public CanalWhatsApp(RestClient.Builder builder, AvisosProperties propriedades) {
        this.cliente = builder.build();
        this.config = propriedades.whatsapp();
    }

    public boolean ligado() {
        return config.ligado();
    }

    /** Numero do Piggu, para o link wa.me. */
    public String numero() {
        return config.numero();
    }

    public boolean tokenDeVerificacaoConfere(String token) {
        return ligado() && token != null && MessageDigest.isEqual(
                config.tokenDeVerificacao().getBytes(StandardCharsets.UTF_8), token.getBytes(StandardCharsets.UTF_8));
    }

    /** Cabecalho X-Hub-Signature-256: "sha256=" e o HMAC do corpo com o App Secret. */
    public boolean assinaturaConfere(byte[] corpo, String cabecalho) {
        if (!ligado() || cabecalho == null || !cabecalho.startsWith("sha256=")) {
            return false;
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(config.segredoDoApp().getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] esperada = HexFormat.of().formatHex(mac.doFinal(corpo)).getBytes(StandardCharsets.US_ASCII);
            return MessageDigest.isEqual(esperada, cabecalho.substring(7).getBytes(StandardCharsets.US_ASCII));
        } catch (GeneralSecurityException erro) {
            throw new IllegalStateException("HmacSHA256 indisponível nesta JVM.", erro);
        }
    }

    /** Resposta a quem acabou de escrever. */
    public boolean responder(String para, String texto) {
        return mandar(Map.of("messaging_product", "whatsapp", "to", para, "type", "text",
                "text", Map.of("body", texto)));
    }

    /** Avisos do dia pelo modelo aprovado: as linhas viram uma so, separadas por ponto. */
    public boolean enviar(String para, Mensagem mensagem) {
        String linhas = String.join(" · ", mensagem.linhas());
        String variavel = linhas.length() > MAXIMO_DA_VARIAVEL ? linhas.substring(0, MAXIMO_DA_VARIAVEL - 1) + "…"
                : linhas;
        return mandar(Map.of("messaging_product", "whatsapp", "to", para, "type", "template",
                "template", Map.of("name", config.modelo(), "language", Map.of("code", "pt_BR"),
                        "components", List.of(Map.of("type", "body",
                                "parameters", List.of(Map.of("type", "text", "text", variavel)))))));
    }

    private boolean mandar(Map<String, Object> corpo) {
        try {
            cliente.post().uri(config.apiUrl() + "/" + config.numeroId() + "/messages")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + config.token())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(corpo)
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (RuntimeException erro) {
            log.warn("WhatsApp nao saiu: {}", erro.getMessage());
            return false;
        }
    }
}
