package com.neo.neoagro.services;

import com.neo.neoagro.models.*;
import com.neo.neoagro.repositories.PlantacaoRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;

@Service
public class PlantacaoService {
    @Autowired private PlantacaoRepository repository;
    @Autowired private AcessoService acesso;
    @Autowired private TerrenoService terrenos;
    @Autowired private SementeService sementes;
    @Autowired private com.neo.neoagro.repositories.ColheitaRepository colheitas;
    @Autowired private com.neo.neoagro.repositories.AplicacaoFertilizanteRepository fertilizacoes;
    @Autowired private com.neo.neoagro.repositories.AplicacaoAgrotoxicoRepository defensivos;

    public List<Plantacao> findAll() { return findAll(acesso.atual()); }
    // Sobrecargas internas: o compartilhamento valida o escopo antes de utilizá-las.
    List<Plantacao> findAll(Usuario titular) { return repository.findAllByTerreno_Usuario_Id(titular.getId()); }
    public Optional<Plantacao> findById(Integer id) { return findById(id, acesso.atual()); }
    Optional<Plantacao> findById(Integer id, Usuario titular) {
        return repository.findById(id).filter(model -> model.getTerreno().getUsuario() != null && titular.getId().equals(model.getTerreno().getUsuario().getId()));
    }
    @Transactional
    public Plantacao create(Plantacao model) { return create(model, acesso.atual()); }
    Plantacao create(Plantacao model, Usuario titular) {
        model.setId(null);
        model.setCriadoEm(null);
        model.setAtualizadoEm(null);
        preparar(model, titular);
        return repository.save(model);
    }
    @Transactional
    public Optional<Plantacao> update(Integer id, Plantacao model) { return update(id, model, acesso.atual()); }
    Optional<Plantacao> update(Integer id, Plantacao model, Usuario titular) {
        return findById(id, titular).map(existing -> {
            preparar(model, titular);
            boolean possuiHistorico = colheitas.existsByPlantacao_Id(id)
                || fertilizacoes.existsByPlantacao_Id(id) || defensivos.existsByPlantacao_Id(id);
            if (possuiHistorico) {
                acesso.validar(existing.getTerreno().getId().equals(model.getTerreno().getId()),
                    "O terreno não pode ser alterado em um cultivo com aplicações ou colheitas registradas.");
                acesso.validar(java.util.Objects.equals(existing.getDataPlantio(), model.getDataPlantio()),
                    "A data de plantio não pode ser alterada em um cultivo com aplicações ou colheitas registradas.");
            }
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
    private void preparar(Plantacao model, Usuario titular) {
        acesso.validar(model.getTerreno() != null && model.getTerreno().getId() != null, "Selecione o terreno.");
        acesso.validar(model.getSemente() != null && model.getSemente().getId() != null, "Selecione a semente.");
        model.setTerreno(terrenos.findById(model.getTerreno().getId(), titular).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Terreno não encontrado.")));
        model.setSemente(sementes.findById(model.getSemente().getId(), titular).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Semente não encontrada.")));
        acesso.texto(model.getTipoCultivo(), "a cultura");
        acesso.positivo(model.getAreaPlantada(), "Área plantada");
        acesso.validar(model.getTerreno().getAreaTotal() == null || model.getAreaPlantada() <= model.getTerreno().getAreaTotal(), "Área plantada excede a área do terreno.");
        acesso.validar(model.getDataPlantio() != null, "Informe a data do plantio.");
    }
}
