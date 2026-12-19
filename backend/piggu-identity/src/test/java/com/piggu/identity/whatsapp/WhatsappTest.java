package com.piggu.identity.whatsapp;

import com.piggu.common.dados.Consentimentos;
import com.piggu.identity.avisos.AvisosProperties;
import com.piggu.identity.avisos.CanalWhatsApp;
import com.piggu.identity.domain.FamiliaService;
import com.piggu.identity.domain.HouseholdInviteRepository;
import com.piggu.identity.domain.RefreshSessionRepository;
import com.piggu.identity.domain.UserAccount;
import com.piggu.identity.domain.UserAccountRepository;
import com.piggu.testing.PostgresIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Ligar o numero pelo codigo, lancar por mensagem e desligar (D-206). */
class WhatsappTest extends PostgresIntegrationTest {

    static final String NUMERO = "5511999998888";

    @MockitoBean
    private CanalWhatsApp canal;

    @MockitoBean
    private LancamentosNoFinanceiro financeiro;

    @Autowired
    private WhatsappService servico;

    @Autowired
    private FamiliaService familias;

    @Autowired
    private UserAccountRepository usuarios;

    @Autowired
    private HouseholdInviteRepository convites;

    @Autowired
    private RefreshSessionRepository sessoes;

    @Autowired
    private JwtDecoder decoder;

    private UserAccount ana;

    @BeforeEach
    void preparar() {
        sessoes.deleteAll();
        convites.deleteAll();
        usuarios.deleteAll();
        ana = familias.criarConta("ana@familia.test", "Ana", Consentimentos.VERSAO_DO_AVISO);
        when(canal.ligado()).thenReturn(true);
        when(canal.numero()).thenReturn("5511900000000");
        when(financeiro.lancar(anyString(), any(), any(), any())).thenReturn("Transporte");
    }

    @Test
    @DisplayName("o codigo liga o numero de quem mandou; a mensagem seguinte vira gasto com o token da pessoa")
    void ligaELanca() {
        WhatsappService.CodigoDoWhatsapp codigo = servico.gerarCodigo(ana.getId());
        assertThat(codigo.link()).isEqualTo("https://wa.me/5511900000000?text=PIGGU%20" + codigo.codigo());

        mensagem("wamid.1", "piggu " + codigo.codigo().toLowerCase());
        assertThat(respostaFinal()).startsWith("Pronto, seu WhatsApp está ligado");
        assertThat(usuarios.findById(ana.getId()).orElseThrow().getWhatsapp()).isEqualTo(NUMERO);

        mensagem("wamid.2", "gastei 35,90 no uber");
        ArgumentCaptor<String> token = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<LeitorDeMensagem.Lancamento> lancamento = ArgumentCaptor.forClass(LeitorDeMensagem.Lancamento.class);
        verify(financeiro).lancar(token.capture(), lancamento.capture(), any(), any());
        assertThat(decoder.decode(token.getValue()).getSubject()).isEqualTo(ana.getId().toString());
        assertThat(lancamento.getValue().valor()).isEqualByComparingTo(new BigDecimal("35.90"));
        assertThat(respostaFinal()).startsWith("Anotado ✅ Gasto de R$").contains("Uber (Transporte)");

        mensagem("wamid.3", "PARAR");
        assertThat(usuarios.findById(ana.getId()).orElseThrow().getWhatsapp()).isNull();
    }

    @Test
    @DisplayName("numero sem conta e codigo errado nao lancam nada")
    void semConta() {
        mensagem("wamid.1", "gastei 10 no pao");
        assertThat(respostaFinal()).contains("ainda não está ligado");
        mensagem("wamid.2", "PIGGU ZZZZZZ");
        assertThat(respostaFinal()).contains("não vale mais");
        verify(financeiro, never()).lancar(anyString(), any(), any(), any());
    }

    @Test
    @DisplayName("a assinatura do webhook e o HMAC do corpo com o segredo do app")
    void assinatura() throws Exception {
        CanalWhatsApp real = new CanalWhatsApp(RestClient.builder(), new AvisosProperties(null, null, null,
                new AvisosProperties.Whatsapp("https://graph.test", "t", "1", "55", "segredo", "v", "m")));
        byte[] corpo = "{\"entry\":[]}".getBytes(StandardCharsets.UTF_8);
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec("segredo".getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        String certa = "sha256=" + HexFormat.of().formatHex(mac.doFinal(corpo));

        assertThat(real.assinaturaConfere(corpo, certa)).isTrue();
        assertThat(real.assinaturaConfere("{\"entry\":[1]}".getBytes(StandardCharsets.UTF_8), certa)).isFalse();
        assertThat(real.assinaturaConfere(corpo, null)).isFalse();
    }

    private void mensagem(String id, String texto) {
        JsonNode aviso = JsonMapper.builder().build().readTree("""
                {"object":"whatsapp_business_account","entry":[{"changes":[{"field":"messages","value":{
                  "messages":[{"from":"%s","id":"%s","type":"text","text":{"body":"%s"}}]}}]}]}
                """.formatted(NUMERO, id, texto));
        servico.receber(aviso);
    }

    private String respostaFinal() {
        ArgumentCaptor<String> texto = ArgumentCaptor.forClass(String.class);
        verify(canal, org.mockito.Mockito.atLeastOnce()).responder(eq(NUMERO), texto.capture());
        return texto.getValue();
    }
}
