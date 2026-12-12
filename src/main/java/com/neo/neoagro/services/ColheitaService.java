package com.neo.neoagro.services;

import com.neo.neoagro.models.*;
import com.neo.neoagro.repositories.ColheitaRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;

@Service
public class ColheitaService {
    @Autowired private ColheitaRepository repository;
    @Autowired private AcessoService acesso;
    @Autowired private PlantacaoService plantacoes;

    public List<Colheita> findAll() { return findAll(acesso.atual()); }
    // Sobrecargas internas: o compartilhamento valida o escopo antes de utilizá-las.
    List<Colheita> findAll(Usuario titular) { return repository.findAllByTerreno_Usuario_Id(titular.getId()); }
    public Optional<Colheita> findById(Integer id) { return findById(id, acesso.atual()); }
    Optional<Colheita> findById(Integer id, Usuario titular) {
        return repository.findById(id).filter(model -> model.getTerreno().getUsuario() != null && titular.getId().equals(model.getTerreno().getUsuario().getId()));
    }
    @Transactional
    public Colheita create(Colheita model) { return create(model, acesso.atual()); }
    Colheita create(Colheita model, Usuario titular) {
        model.setId(null);
        model.setCriadoEm(null);
        model.setAtualizadoEm(null);
        preparar(model, titular);
        return repository.save(model);
    }
    @Transactional
    public Optional<Colheita> update(Integer id, Colheita model) { return update(id, model, acesso.atual()); }
    Optional<Colheita> update(Integer id, Colheita model, Usuario titular) {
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
    private void preparar(Colheita model, Usuario titular) {
        acesso.validar(model.getPlantacao() != null && model.getPlantacao().getId() != null, "Selecione o cultivo.");
        var plantacao = plantacoes.findById(model.getPlantacao().getId(), titular).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cultivo não encontrado."));
        model.setPlantacao(plantacao);
        model.setTerreno(plantacao.getTerreno());
        acesso.validar(model.getDataColheita() != null, "Informe a data da colheita.");
        acesso.validar(plantacao.getDataPlantio() == null || !model.getDataColheita().isBefore(plantacao.getDataPlantio()), "Colheita não pode ocorrer antes do plantio.");
        acesso.positivo(model.getQuantidadeTotalColhida(), "Quantidade colhida");
        acesso.validar(model.getUmidadeGrao() == null || (Double.isFinite(model.getUmidadeGrao()) && model.getUmidadeGrao() >= 0 && model.getUmidadeGrao() <= 100), "Umidade deve estar entre 0 e 100%.");
    }
}
