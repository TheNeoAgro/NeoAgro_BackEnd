package com.neo.neoagro.services;

import com.neo.neoagro.models.Usuario;
import com.neo.neoagro.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    @Autowired private UsuarioRepository usuarios;
    @Autowired private PasswordEncoder encoder;
    @Autowired private AcessoService acesso;
    @Autowired private ConviteAcessoService convites;

    @Transactional
    public Usuario registrar(Usuario entrada, String codigo) {
        acesso.texto(entrada.getNome(), "seu nome");
        acesso.validar(entrada.getEmail() != null && entrada.getEmail().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"), "Informe um e-mail válido.");
        acesso.validar(Boolean.TRUE.equals(entrada.getTermosAceitos()), "É necessário aceitar os termos de uso.");
        validarSenha(entrada.getSenha());
        acesso.validar(!usuarios.existsByEmailIgnoreCase(entrada.getEmail().trim()), "Não foi possível criar a conta com os dados informados.");
        String perfil = convites.consumir(codigo, entrada.getEmail());
        // Perfil vem do convite; IDs e permissões não são definidos pelo formulário.
        Usuario usuario = new Usuario();
        usuario.setNome(entrada.getNome().trim());
        usuario.setEmail(entrada.getEmail().trim().toLowerCase(java.util.Locale.ROOT));
        usuario.setSenha(encoder.encode(entrada.getSenha()));
        usuario.setPerfil(perfil);
        usuario.setTelefone(entrada.getTelefone());
        usuario.setDataNascimento(entrada.getDataNascimento());
        usuario.setTermosAceitos(true);
        return usuarios.save(usuario);
    }
    public void validarSenha(String senha) {
        acesso.validar(senha != null && senha.length() >= 10 && senha.getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 72,
            "A senha deve ter pelo menos 10 caracteres e no máximo 72 bytes.");
    }
}
