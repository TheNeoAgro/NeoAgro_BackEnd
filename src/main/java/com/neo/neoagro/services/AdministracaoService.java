package com.neo.neoagro.services;

import org.springframework.beans.factory.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Service
public class AdministracaoService {
    @Autowired private AcessoService acesso;
    @Value("${neoagro.acesso.admin-emails:${NEOAGRO_ADMIN_EMAILS:}}")
    private String emails;

    public boolean emailAutorizado(String email) {
        return email != null && Arrays.stream(emails.split(","))
            .map(String::trim).filter(s -> !s.isEmpty()).anyMatch(email.trim()::equalsIgnoreCase);
    }
    public boolean podeGerenciar() { return emailAutorizado(acesso.atual().getEmail()); }
    public void exigir() {
        if (!podeGerenciar()) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Seu e-mail não está autorizado a gerenciar acessos.");
    }
}
