package com.neo.neoagro.services;

import com.neo.neoagro.models.*;
import com.neo.neoagro.repositories.AnaliseSoloRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;

@Service
public class AnaliseSoloService {
    @Autowired private AnaliseSoloRepository repository;
    @Autowired private AcessoService acesso;
    @Autowired private TerrenoService terrenos;

    public List<AnaliseSolo> findAll() { return findAll(acesso.atual()); }
    // Sobrecargas internas: o compartilhamento valida o escopo antes de utilizá-las.
    List<AnaliseSolo> findAll(Usuario titular) { return repository.findAllByTerreno_Usuario_Id(titular.getId()); }
    public Optional<AnaliseSolo> findById(Integer id) { return findById(id, acesso.atual()); }
    Optional<AnaliseSolo> findById(Integer id, Usuario titular) {
        return repository.findById(id).filter(model -> model.getTerreno().getUsuario() != null && titular.getId().equals(model.getTerreno().getUsuario().getId()));
    }
    @Transactional
    public AnaliseSolo create(AnaliseSolo model) { return create(model, acesso.atual()); }
    AnaliseSolo create(AnaliseSolo model, Usuario titular) {
        model.setId(null);
        model.setCriadoEm(null);
        model.setAtualizadoEm(null);
        preparar(model, titular);
        return repository.save(model);
    }
    @Transactional
    public Optional<AnaliseSolo> update(Integer id, AnaliseSolo model) { return update(id, model, acesso.atual()); }
    Optional<AnaliseSolo> update(Integer id, AnaliseSolo model, Usuario titular) {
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
    private void preparar(AnaliseSolo model, Usuario titular) {
        acesso.validar(model.getTerreno() != null && model.getTerreno().getId() != null, "Selecione o terreno.");
        model.setTerreno(terrenos.findById(model.getTerreno().getId(), titular).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Terreno não encontrado.")));
        acesso.validar(model.getDataAnalise() != null, "Informe a data da análise.");
        acesso.validar(model.getPh() == null || (Double.isFinite(model.getPh()) && model.getPh() >= 0 && model.getPh() <= 14), "pH deve estar entre 0 e 14.");
        acesso.validar(model.getUmidade() == null || (Double.isFinite(model.getUmidade()) && model.getUmidade() >= 0 && model.getUmidade() <= 100), "Umidade deve estar entre 0 e 100%.");
    }
}
