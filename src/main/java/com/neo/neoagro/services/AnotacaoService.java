package com.neo.neoagro.services;

import com.neo.neoagro.models.*;
import com.neo.neoagro.repositories.AnotacaoRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;

@Service
public class AnotacaoService {
    @Autowired private AnotacaoRepository repository;
    @Autowired private AcessoService acesso;
    @Autowired private TerrenoService terrenos;

    public List<Anotacao> findAll() { return repository.findAllByTerreno_Usuario_Id(acesso.atual().getId()); }
    public Optional<Anotacao> findById(Integer id) {
        return repository.findById(id).filter(model -> acesso.pertence(model.getTerreno().getUsuario()));
    }
    @Transactional
    public Anotacao create(Anotacao model) {
        model.setId(null);
        model.setCriadoEm(null);
        model.setAtualizadoEm(null);
        preparar(model);
        return repository.save(model);
    }
    @Transactional
    public Optional<Anotacao> update(Integer id, Anotacao model) {
        return findById(id).map(existing -> {
            preparar(model);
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
    private void preparar(Anotacao model) {
        acesso.validar(model.getTerreno() != null && model.getTerreno().getId() != null, "Selecione o terreno.");
        model.setTerreno(terrenos.findById(model.getTerreno().getId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Terreno não encontrado.")));
        acesso.validar("AGRONOMO".equals(acesso.atual().getPerfil()), "Anotações técnicas são registradas pelo agrônomo.");
        acesso.texto(model.getDescricao(), "a observação técnica");
        model.setUsuario(acesso.atual());
    }
}
