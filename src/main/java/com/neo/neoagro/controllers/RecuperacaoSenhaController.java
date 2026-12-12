package com.neo.neoagro.controllers;

import com.neo.neoagro.services.*;
import jakarta.servlet.http.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.http.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import java.util.concurrent.RejectedExecutionException;

@RestController @RequestMapping("/api/auth/recuperacao")
public class RecuperacaoSenhaController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(RecuperacaoSenhaController.class);
    private final RecuperacaoSenhaService service;
    private final RecuperacaoEntregaService entrega;
    private final RecuperacaoLimite limite;
    private final TaskExecutor executor;
    public RecuperacaoSenhaController(RecuperacaoSenhaService service, RecuperacaoEntregaService entrega,
            RecuperacaoLimite limite, @Qualifier("recuperacaoExecutor") TaskExecutor executor) {
        this.service = service; this.entrega = entrega; this.limite = limite; this.executor = executor;
    }
    public record Pedido(@NotBlank @Email @Size(max=254) String email) { }
    public record NovaSenha(@NotBlank @Pattern(regexp="[A-Za-z0-9_-]{43}", message="Link de recuperação inválido.") String token,
            @NotBlank @Size(min=10, max=72, message="Use uma senha de 10 a 72 caracteres.") String senha) { }
    @GetMapping
    public ResponseEntity<?> configuracao() {
        entrega.verificarDisponibilidade();
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Map.of("entrega", entrega.modo()));
    }
    @PostMapping
    public ResponseEntity<?> solicitar(@Valid @RequestBody Pedido pedido, HttpServletRequest req) {
        entrega.verificarDisponibilidade();
        String email = pedido.email().trim().toLowerCase(Locale.ROOT);
        limite.verificar("ip:" + req.getRemoteAddr(), 10);
        limite.verificar("email:" + RecuperacaoSenhaService.hash(email), 3);
        try {
            // Resposta independente de existência da conta e latência do SMTP.
            executor.execute(() -> {
                try { service.solicitar(email); }
                catch (RuntimeException ex) { log.error("Falha na entrega de recuperação. Verifique o serviço de e-mail/caixa local. Tipo: {}", ex.getClass().getSimpleName()); }
            });
        } catch (RejectedExecutionException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Recuperação temporariamente ocupada. Tente novamente em alguns minutos.");
        }
        return ResponseEntity.accepted().cacheControl(CacheControl.noStore()).body(Map.of("entrega", entrega.modo(),
            "message", "Se este e-mail tiver uma conta ativa, você receberá um link de recuperação. O link vale por 20 minutos."));
    }
    @PostMapping("/redefinir")
    public ResponseEntity<Void> redefinir(@Valid @RequestBody NovaSenha pedido, HttpServletRequest req) {
        limite.verificar("reset:" + req.getRemoteAddr(), 30);
        service.redefinir(pedido.token(), pedido.senha());
        var session = req.getSession(false); if (session != null) session.invalidate();
        SecurityContextHolder.clearContext();
        return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();
    }
}
