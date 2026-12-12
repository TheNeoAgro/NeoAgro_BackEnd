package com.neo.neoagro.services;

import com.neo.neoagro.models.ConviteAcesso;
import com.neo.neoagro.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.*;
import java.util.*;

@Service
public class ConviteAcessoService {
    @Autowired private ConviteAcessoRepository repository;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private AcessoService acesso;
    @Autowired private AdministracaoService administracao;
    private final SecureRandom random = new SecureRandom();

    public record Emitido(ConviteAcesso convite, String codigo) {}

    @Transactional
    public Emitido gerar(String email, String perfil, int dias) {
        administracao.exigir();
        validarEmail(email);
        acesso.validar(Set.of("AGRICULTOR", "AGRONOMO").contains(perfil == null ? "" : perfil), "Selecione o perfil do usuário.");
        acesso.validar(dias >= 1 && dias <= 30, "A validade deve ser de 1 a 30 dias.");
        acesso.validar(!usuarios.existsByEmailIgnoreCase(email.trim()), "Este e-mail já possui uma conta.");
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String codigo = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        ConviteAcesso convite = novo(email, perfil, codigo, dias);
        convite.setCriadoPor(acesso.atual());
        return new Emitido(repository.save(convite), codigo);
    }

    public List<ConviteAcesso> listar() {
        administracao.exigir();
        return repository.findTop100ByOrderByCriadoEmDesc();
    }

    @Transactional
    public void revogar(Integer id) {
        administracao.exigir();
        ConviteAcesso convite = repository.bloquearPorId(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Código não encontrado."));
        if (!disponivel(convite)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Este código já está indisponível.");
        convite.setRevogadoEm(Instant.now());
        repository.save(convite);
    }

    // Participa da mesma transação da criação da conta; falhas não gastam o código.
    @Transactional
    public String consumir(String codigo, String email) {
        if (codigo == null || !codigo.trim().matches("[A-Za-z0-9_-]{43}")) throw invalido();
        ConviteAcesso convite = repository.findByCodigoHash(hash(codigo.trim())).orElseThrow(this::invalido);
        if (!disponivel(convite) || !convite.getEmail().equalsIgnoreCase(email.trim())) throw invalido();
        convite.setUtilizadoEm(Instant.now());
        repository.save(convite);
        return convite.getPerfil();
    }

    @Transactional
    public void inicializar(String email, String codigo) {
        if (codigo == null || codigo.isBlank()) return;
        validarEmail(email);
        if (!administracao.emailAutorizado(email) || !codigo.matches("[A-Za-z0-9_-]{43}"))
            throw new IllegalStateException("Configure o e-mail inicial na lista de administradores e um código seguro de 43 caracteres.");
        if (usuarios.existsByEmailIgnoreCase(email.trim()) || repository.existsByChaveInicial("PRIMEIRO_ADMIN")) return;
        ConviteAcesso convite = novo(email, "AGRICULTOR", codigo, 7);
        convite.setChaveInicial("PRIMEIRO_ADMIN");
        repository.save(convite);
    }

    private ConviteAcesso novo(String email, String perfil, String codigo, int dias) {
        ConviteAcesso convite = new ConviteAcesso();
        convite.setEmail(email.trim().toLowerCase(Locale.ROOT));
        convite.setPerfil(perfil);
        convite.setCodigoHash(hash(codigo));
        convite.setCriadoEm(Instant.now());
        convite.setExpiraEm(convite.getCriadoEm().plus(Duration.ofDays(dias)));
        return convite;
    }
    private boolean disponivel(ConviteAcesso convite) {
        return convite.getUtilizadoEm() == null && convite.getRevogadoEm() == null && convite.getExpiraEm().isAfter(Instant.now());
    }
    private void validarEmail(String email) {
        acesso.validar(email != null && email.trim().length() <= 254 && email.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"), "Informe um e-mail válido.");
    }
    private ResponseStatusException invalido() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Código inválido, indisponível ou destinado a outro e-mail. Solicite um novo código ao administrador.");
    }
    public static String hash(String codigo) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(codigo.getBytes(StandardCharsets.UTF_8))); }
        catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
}
