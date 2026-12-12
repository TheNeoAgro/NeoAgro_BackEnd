package com.neo.neoagro.services;

import com.neo.neoagro.models.*;
import com.neo.neoagro.repositories.TerrenoRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;

@Service
public class TerrenoService {
    @Autowired private TerrenoRepository repository;
    @Autowired private AcessoService acesso;


    public List<Terreno> findAll() { return findAll(acesso.atual()); }
    // Sobrecargas internas: o compartilhamento valida o escopo antes de utilizá-las.
    List<Terreno> findAll(Usuario titular) { return repository.findAllByUsuario_Id(titular.getId()); }
    public Optional<Terreno> findById(Integer id) { return findById(id, acesso.atual()); }
    Optional<Terreno> findById(Integer id, Usuario titular) {
        return repository.findById(id).filter(model -> model.getUsuario() != null && titular.getId().equals(model.getUsuario().getId()));
    }
    @Transactional
    public Terreno create(Terreno model) { return create(model, acesso.atual()); }
    Terreno create(Terreno model, Usuario titular) {
        model.setId(null);
        model.setCriadoEm(null);
        model.setAtualizadoEm(null);
        preparar(model, titular);
        return repository.save(model);
    }
    @Transactional
    public Optional<Terreno> update(Integer id, Terreno model) { return update(id, model, acesso.atual()); }
    Optional<Terreno> update(Integer id, Terreno model, Usuario titular) {
        return findById(id, titular).map(existing -> {
            preparar(model, titular);
            BeanUtils.copyProperties(model, existing, "id", "criadoEm", "atualizadoEm",
                "leiProtecaoVegetacao", "zoneamento", "regularidadeFiscal", "conformidadeLegislacao");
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
    private void preparar(Terreno model, Usuario titular) {
        acesso.texto(model.getApelido(), "o nome do terreno");
        acesso.validar(model.getLatitude() != null && model.getLatitude().doubleValue() >= -90 && model.getLatitude().doubleValue() <= 90, "Latitude deve estar entre -90 e 90.");
        acesso.validar(model.getLongitude() != null && model.getLongitude().doubleValue() >= -180 && model.getLongitude().doubleValue() <= 180, "Longitude deve estar entre -180 e 180.");
        acesso.positivo(model.getAreaTotal(), "Área do terreno");
        model.setUsuario(titular);
    }
}
