package com.neo.neoagro.services;
import com.neo.neoagro.models.Usuario;
import com.neo.neoagro.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;
@Service
public class UsuarioService {
    @Autowired private UsuarioRepository repository;
    @Autowired private AcessoService acesso;
    public List<Usuario> findAll() { return List.of(acesso.atual()); }
    public Optional<Usuario> findById(Integer id) { return repository.findById(id).filter(acesso::pertence); }
    public Usuario create(Usuario model) {
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Ative a conta com um código de acesso fornecido pelo administrador.");
    }
    @Transactional
    public Optional<Usuario> update(Integer id, Usuario dados) {
        return findById(id).map(usuario -> {
            acesso.texto(dados.getNome(), "seu nome");
            usuario.setNome(dados.getNome().trim());
            usuario.setTelefone(dados.getTelefone());
            usuario.setDataNascimento(dados.getDataNascimento());
            return repository.save(usuario);
        });
    }
    public boolean delete(Integer id) {
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "A exclusão de contas não está disponível nesta versão.");
    }
}
