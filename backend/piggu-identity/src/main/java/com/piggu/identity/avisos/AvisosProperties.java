package com.piggu.identity.avisos;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Canais dos avisos fora do app. Cada canal so liga com as proprias credenciais; sem
 * elas o lembrete diario roda, registra no log e nao marca nada como enviado.
 *
 * @param email e-mail por API HTTP (formato da Resend: POST com from, to, subject, text)
 * @param apns  push no iPhone pela Apple (chave .p8 de autenticacao por token)
 * @param fcm   push no Android pelo Firebase Cloud Messaging (conta de servico do Google)
 * @param whatsapp WhatsApp Cloud API da Meta: avisos e lancamentos por mensagem (D-206)
 */
@ConfigurationProperties(prefix = "piggu.avisos")
public record AvisosProperties(Email email, Apns apns, Fcm fcm, Whatsapp whatsapp) {

    public AvisosProperties {
        email = email == null ? new Email(null, null, null) : email;
        apns = apns == null ? new Apns(null, null, null, null, false) : apns;
        fcm = fcm == null ? new Fcm(null) : fcm;
        whatsapp = whatsapp == null ? new Whatsapp(null, null, null, null, null, null, null) : whatsapp;
    }

    public record Email(String apiUrl, String apiKey, String remetente) {
        public boolean ligado() {
            return preenchido(apiUrl) && preenchido(apiKey) && preenchido(remetente);
        }
    }

    /**
     * @param chave   conteudo do arquivo AuthKey_XXXX.p8 (PEM PKCS#8)
     * @param sandbox true manda para o ambiente de desenvolvimento da Apple (app do Xcode)
     */
    public record Apns(String teamId, String keyId, String chave, String bundleId, boolean sandbox) {
        public boolean ligado() {
            return preenchido(teamId) && preenchido(keyId) && preenchido(chave) && preenchido(bundleId);
        }
    }

    /** @param contaDeServico conteudo do JSON da conta de servico do projeto do Firebase */
    public record Fcm(String contaDeServico) {
        public boolean ligado() {
            return preenchido(contaDeServico);
        }
    }

    /**
     * @param apiUrl             Graph API com a versao, ex.: https://graph.facebook.com/v23.0
     * @param token              token permanente do usuario de sistema do WhatsApp Business
     * @param numeroId           Phone number ID do numero do Piggu (nao e o numero)
     * @param numero             o numero do Piggu so com digitos, para o link wa.me
     * @param segredoDoApp       App Secret do app da Meta: assina os webhooks
     * @param tokenDeVerificacao o que o painel da Meta manda ao cadastrar o webhook
     * @param modelo             modelo aprovado dos avisos, com uma variavel no corpo
     */
    public record Whatsapp(String apiUrl, String token, String numeroId, String numero, String segredoDoApp,
                           String tokenDeVerificacao, String modelo) {
        public boolean ligado() {
            return preenchido(apiUrl) && preenchido(token) && preenchido(numeroId) && preenchido(numero)
                    && preenchido(segredoDoApp) && preenchido(tokenDeVerificacao);
        }
    }

    private static boolean preenchido(String valor) {
        return valor != null && !valor.isBlank();
    }
}
