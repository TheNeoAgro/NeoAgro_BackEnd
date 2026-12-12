package com.neo.neoagro.services;

import com.neo.neoagro.models.Usuario;
import com.neo.neoagro.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AcessoService {
    @Autowired private UsuarioRepository usuarios;
    public Usuario atual() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Entre na sua conta.");
        return usuarios.findByEmailIgnoreCase(auth.getName()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
    public boolean pertence(Usuario usuario) { return usuario != null && atual().getId().equals(usuario.getId()); }
    public void exigir(Usuario usuario) {
        if (!pertence(usuario)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro não encontrado.");
    }
    public void validar(boolean condicao, String mensagem) {
        if (!condicao) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }
    public void texto(String texto, String campo) { validar(texto != null && !texto.isBlank(), "Informe " + campo + "."); }
    public void positivo(Double numero, String campo) { validar(numero != null && Double.isFinite(numero) && numero > 0, campo + " deve ser maior que zero."); }
}
