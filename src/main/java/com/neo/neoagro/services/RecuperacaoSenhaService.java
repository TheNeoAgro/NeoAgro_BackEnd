package com.neo.neoagro.services;

import com.neo.neoagro.models.*;
import com.neo.neoagro.repositories.*;
import jakarta.persistence.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.Instant;
import java.util.*;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
public class RecuperacaoSenhaService {
    private final UsuarioRepository usuarios;
    private final RecuperacaoSenhaRepository tokens;
    private final RecuperacaoEntregaService entrega;
    private final AuthService auth;
    private final PasswordEncoder encoder;
    @PersistenceContext private EntityManager em;
    private final SecureRandom random = new SecureRandom();
    public RecuperacaoSenhaService(UsuarioRepository usuarios, RecuperacaoSenhaRepository tokens,
            RecuperacaoEntregaService entrega, AuthService auth, PasswordEncoder encoder) {
        this.usuarios = usuarios; this.tokens = tokens; this.entrega = entrega; this.auth = auth; this.encoder = encoder;
    }
    @Transactional
    public void solicitar(String email) {
        var encontrado = usuarios.findByEmailIgnoreCase(email.trim());
        if (encontrado.isEmpty()) return;
        Usuario usuario = encontrado.get();
        em.refresh(usuario, LockModeType.PESSIMISTIC_WRITE);
        byte[] bytes = new byte[32]; random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        RecuperacaoSenha pedido = tokens.findById(usuario.getId()).orElseGet(RecuperacaoSenha::new);
        pedido.setUsuarioId(usuario.getId()); pedido.setTokenHash(hash(token)); pedido.setSenhaHash(usuario.getSenha());
        pedido.setExpiraEm(Instant.now().plusSeconds(1200)); pedido.setUsadoEm(null);
        tokens.saveAndFlush(pedido);
        // Se a entrega falhar, a transação preserva o link anterior e a senha atual.
        entrega.enviar(usuario.getEmail(), token);
    }
    @Transactional
    public void redefinir(String token, String senha) {
        auth.validarSenha(senha);
        String hash = hash(token);
        RecuperacaoSenha pedido = tokens.findByTokenHash(hash).orElseThrow(this::invalido);
        // Ordem de bloqueio igual à emissão, evitando corrida entre emissão e consumo.
        Usuario usuario = em.find(Usuario.class, pedido.getUsuarioId(), LockModeType.PESSIMISTIC_WRITE);
        if (usuario == null || !Objects.equals(usuario.getSenha(), pedido.getSenhaHash())
                || tokens.consumir(hash, Instant.now()) != 1) throw invalido();
        usuario.setSenha(encoder.encode(senha));
        usuarios.save(usuario);
    }
    private ResponseStatusException invalido() {
        return new ResponseStatusException(BAD_REQUEST, "Este link é inválido, expirou ou já foi usado. Solicite outro link.");
    }
    public static String hash(String valor) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(valor.getBytes(StandardCharsets.UTF_8))); }
        catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
}
