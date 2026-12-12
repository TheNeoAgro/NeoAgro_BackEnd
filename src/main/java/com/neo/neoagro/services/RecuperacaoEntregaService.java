package com.neo.neoagro.services;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import static org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE;

@Service
public class RecuperacaoEntregaService {
    private final ObjectProvider<JavaMailSender> mail;
    private final String modo, origem, remetente;
    private final boolean previewLocal;
    public RecuperacaoEntregaService(ObjectProvider<JavaMailSender> mail, Environment env,
            @Value("${neoagro.recuperacao.entrega:smtp}") String modo,
            @Value("${neoagro.recuperacao.frontend-url:}") String origem,
            @Value("${neoagro.recuperacao.remetente:}") String remetente) {
        this.mail = mail; this.modo = modo; this.origem = origem; this.remetente = remetente;
        this.previewLocal = Arrays.asList(env.getActiveProfiles()).contains("preview") && Set.of("127.0.0.1", "::1").contains(env.getProperty("server.address", ""));
        if (!Set.of("smtp", "local").contains(modo)) throw new IllegalStateException("Entrega de recuperação inválida.");
        if (modo.equals("local") && (!Arrays.asList(env.getActiveProfiles()).contains("preview")
                || !Set.of("127.0.0.1", "::1").contains(env.getProperty("server.address", ""))))
            throw new IllegalStateException("Entrega local exige perfil preview e servidor em loopback.");
    }
    public String modo() { return modo.equals("local") ? "local" : "email"; }
    public void verificarDisponibilidade() {
        boolean valida = false;
        try {
            URI uri = URI.create(origem);
            boolean local = previewLocal && Set.of("localhost", "127.0.0.1", "::1").contains(uri.getHost());
            valida = uri.getHost() != null && uri.getUserInfo() == null && uri.getQuery() == null && uri.getFragment() == null
                && (uri.getPath().isEmpty() || uri.getPath().equals("/"))
                && ("https".equals(uri.getScheme()) || (local && "http".equals(uri.getScheme())));
        } catch (RuntimeException ignored) { }
        if (!valida || (modo.equals("smtp") && (mail.getIfAvailable() == null || remetente.isBlank() || (mail.getIfAvailable() instanceof org.springframework.mail.javamail.JavaMailSenderImpl smtp && (smtp.getPassword() == null || smtp.getPassword().isBlank())))))
            throw new ResponseStatusException(SERVICE_UNAVAILABLE, "A entrega de recuperação ainda não foi configurada. Contate o responsável pelo sistema.");
    }
    public void enviar(String email, String token) {
        verificarDisponibilidade();
        String link = origem.replaceAll("/+$", "") + "/recsenha#token=" + token;
        String texto = "Foi solicitada a recuperação da sua conta no NEO AGRO.\n\n"
            + "Abra este link para escolher uma nova senha (válido por 20 minutos, uma única vez):\n"
            + link + "\n\nSe não foi você, ignore esta mensagem. Sua senha continua a mesma.\n";
        if (modo.equals("local")) {
            // Caixa de saída de desenvolvimento, fora da pasta pública e ignorada pelo Git.
            Path dir = Path.of(".local", "recuperacao");
            try {
                Files.createDirectories(dir);
                Path file = dir.resolve("recuperacao-" + UUID.randomUUID() + ".txt");
                Files.writeString(file, "Para: " + email + "\nGerado em: " + Instant.now() + "\n\n" + texto,
                    StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
            } catch (java.io.IOException e) { throw new IllegalStateException("Não foi possível gravar a entrega local."); }
        } else {
            SimpleMailMessage mensagem = new SimpleMailMessage();
            mensagem.setFrom(remetente); mensagem.setTo(email);
            mensagem.setSubject("NEO AGRO — Recuperar senha"); mensagem.setText(texto);
            mail.getObject().send(mensagem);
        }
    }
}
