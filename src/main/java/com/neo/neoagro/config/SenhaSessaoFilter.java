package com.neo.neoagro.config;

import com.neo.neoagro.repositories.UsuarioRepository;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.Objects;

public class SenhaSessaoFilter extends OncePerRequestFilter {
    public static final String ATRIBUTO = "NEOAGRO_SENHA_SESSAO";
    private final UsuarioRepository usuarios;
    public SenhaSessaoFilter(UsuarioRepository usuarios) { this.usuarios = usuarios; }
    @Override protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        var session = req.getSession(false);
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (session != null && auth != null && session.getAttribute(ATRIBUTO) instanceof String anterior) {
            String atual = usuarios.findByEmailIgnoreCase(auth.getName()).map(u -> u.getSenha()).orElse(null);
            if (!Objects.equals(anterior, atual)) {
                session.invalidate(); SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(req, res);
    }
}
