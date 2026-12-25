package com.piggu.identity.api;

import com.piggu.common.security.AuthUser;
import com.piggu.common.security.CurrentUser;
import com.piggu.identity.avisos.CanalWhatsApp;
import com.piggu.identity.domain.AuthService;
import com.piggu.identity.whatsapp.WhatsappService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.ObjectMapper;

/** WhatsApp (D-206): ligar o numero a conta e o webhook da Meta. */
@Tag(name = "WhatsApp", description = "Lançar gastos e receber avisos pelo WhatsApp.")
@RestController
public class WhatsappController {

    private final WhatsappService servico;
    private final CanalWhatsApp canal;
    private final AuthService contas;
    private final ObjectMapper json;

    public WhatsappController(WhatsappService servico, CanalWhatsApp canal, AuthService contas, ObjectMapper json) {
        this.servico = servico;
        this.canal = canal;
        this.contas = contas;
        this.json = json;
    }

    @Operation(summary = "Gerar o código para ligar o WhatsApp")
    @PostMapping("/api/auth/me/whatsapp")
    public WhatsappService.CodigoDoWhatsapp ligar(@AuthUser CurrentUser usuario) {
        contas.exigirEmailConfirmado(usuario.id());
        return servico.gerarCodigo(usuario.id());
    }

    @Operation(summary = "Desligar o WhatsApp")
    @DeleteMapping("/api/auth/me/whatsapp")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desligar(@AuthUser CurrentUser usuario) {
        servico.desligar(usuario.id());
    }

    /** A Meta confere o endereco uma vez, ao cadastrar o webhook no painel. */
    @Operation(summary = "Verificação do webhook pela Meta (servidor para servidor)")
    @SecurityRequirements
    @GetMapping("/api/whatsapp/webhook")
    public ResponseEntity<String> verificar(@RequestParam(name = "hub.mode", required = false) String modo,
                                            @RequestParam(name = "hub.verify_token", required = false) String token,
                                            @RequestParam(name = "hub.challenge", required = false) String desafio) {
        if ("subscribe".equals(modo) && canal.tokenDeVerificacaoConfere(token) && desafio != null) {
            return ResponseEntity.ok(desafio);
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    /** Aberto: quem prova a origem e a assinatura HMAC do cabecalho, nao um token. */
    @Operation(summary = "Mensagens do WhatsApp (servidor para servidor, não é para o app)")
    @SecurityRequirements
    @PostMapping("/api/whatsapp/webhook")
    public ResponseEntity<Void> receber(@RequestBody byte[] corpo,
                                        @RequestHeader(value = "X-Hub-Signature-256", required = false) String assinatura) {
        if (!canal.ligado()) {
            return ResponseEntity.notFound().build();
        }
        if (!canal.assinaturaConfere(corpo, assinatura)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        // Responde 200 mesmo quando uma mensagem falha: cada uma ja respondeu a pessoa, e um
        // erro aqui faria a Meta reenviar o lote inteiro.
        servico.receber(json.readTree(corpo));
        return ResponseEntity.ok().build();
    }
}
