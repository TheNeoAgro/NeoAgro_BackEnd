package com.neo.neoagro.services;

import com.neo.neoagro.models.*;
import com.neo.neoagro.repositories.FertilizanteRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;

@Service
public class FertilizanteService {
    @Autowired private FertilizanteRepository repository;
    @Autowired private AcessoService acesso;


    public List<Fertilizante> findAll() { return findAll(acesso.atual()); }
    // Sobrecargas internas: o compartilhamento valida o escopo antes de utilizá-las.
    List<Fertilizante> findAll(Usuario titular) { return repository.findAllByUsuario_Id(titular.getId()); }
    public Optional<Fertilizante> findById(Integer id) { return findById(id, acesso.atual()); }
    Optional<Fertilizante> findById(Integer id, Usuario titular) {
        return repository.findById(id).filter(model -> model.getUsuario() != null && titular.getId().equals(model.getUsuario().getId()));
    }
    @Transactional
    public Fertilizante create(Fertilizante model) { return create(model, acesso.atual()); }
    Fertilizante create(Fertilizante model, Usuario titular) {
        model.setId(null);
        model.setCriadoEm(null);
        model.setAtualizadoEm(null);
        preparar(model, titular);
        return repository.save(model);
    }
    @Transactional
    public Optional<Fertilizante> update(Integer id, Fertilizante model) { return update(id, model, acesso.atual()); }
    Optional<Fertilizante> update(Integer id, Fertilizante model, Usuario titular) {
        return findById(id, titular).map(existing -> {
            preparar(model, titular);
            BeanUtils.copyProperties(model, existing, "id", "criadoEm", "atualizadoEm");
            return repository.save(existing);
        });
    }
    @Transactional
    public boolean delete(Integer id) {
        var model = findById(id);
        if (model.isEmpty()) return false;
        repository.delete(model.get());
        return true;
    }
    private void preparar(Fertilizante model, Usuario titular) {
        acesso.texto(model.getNome(), "o nome do produto");
        model.setUsuario(titular);
    }
}
