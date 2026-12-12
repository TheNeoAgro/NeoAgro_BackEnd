package com.neo.neoagro.controllers;

import com.neo.neoagro.models.Usuario;
import com.neo.neoagro.services.*;
import jakarta.servlet.http.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.*;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired private AuthService service;
    @Autowired private AcessoService acesso;
    @Autowired private AuthenticationManager manager;
    @Autowired private SecurityContextRepository contexts;

    public record Login(@NotBlank(message="Informe o e-mail.") String email, @NotBlank(message="Informe a senha.") String senha) {}
    public record Cadastro(@NotBlank @Size(max=150) String nome, @NotBlank @Email @Size(max=254) String email,
        @NotBlank @Size(max=72) String senha, @Size(max=20) String telefone, Boolean termosAceitos,
        @NotBlank @Size(max=128) String codigoAcesso) {}
    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) { return Map.of("token", token.getToken(), "headerName", token.getHeaderName()); }
    @PostMapping("/register")
    @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
    public Usuario register(@Valid @RequestBody Cadastro cadastro) {
        Usuario usuario = new Usuario();
        usuario.setNome(cadastro.nome());
        usuario.setEmail(cadastro.email());
        usuario.setSenha(cadastro.senha());
        usuario.setTelefone(cadastro.telefone());
        usuario.setTermosAceitos(cadastro.termosAceitos());
        return service.registrar(usuario, cadastro.codigoAcesso());
    }
    @PostMapping("/login")
    public Usuario login(@Valid @RequestBody Login login, HttpServletRequest req, HttpServletResponse res) {
        var auth = manager.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(login.email().trim(), login.senha()));
        if (req.getSession(false) != null) req.changeSessionId();
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        contexts.saveContext(context, req, res);
        new HttpSessionCsrfTokenRepository().saveToken(null, req, res);
        var usuario = acesso.atual();
        req.getSession().setAttribute(com.neo.neoagro.config.SenhaSessaoFilter.ATRIBUTO, usuario.getSenha());
        return usuario;
    }
    @GetMapping("/me") public Usuario me() { return acesso.atual(); }
}
