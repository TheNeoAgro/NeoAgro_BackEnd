package com.neo.neoagro.services;

import com.neo.neoagro.models.*;
import com.neo.neoagro.repositories.AplicacaoFertilizanteRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;

@Service
public class AplicacaoFertilizanteService {
    @Autowired private AplicacaoFertilizanteRepository repository;
    @Autowired private AcessoService acesso;
    @Autowired private PlantacaoService plantacoes;
    @Autowired private FertilizanteService produtos;

    public List<AplicacaoFertilizante> findAll() { return findAll(acesso.atual()); }
    // Sobrecargas internas: o compartilhamento valida o escopo antes de utilizá-las.
    List<AplicacaoFertilizante> findAll(Usuario titular) { return repository.findAllByTerreno_Usuario_Id(titular.getId()); }
    public Optional<AplicacaoFertilizante> findById(Integer id) { return findById(id, acesso.atual()); }
    Optional<AplicacaoFertilizante> findById(Integer id, Usuario titular) {
        return repository.findById(id).filter(model -> model.getTerreno().getUsuario() != null && titular.getId().equals(model.getTerreno().getUsuario().getId()));
    }
    @Transactional
    public AplicacaoFertilizante create(AplicacaoFertilizante model) { return create(model, acesso.atual()); }
    AplicacaoFertilizante create(AplicacaoFertilizante model, Usuario titular) {
        model.setId(null);
        model.setCriadoEm(null);
        model.setAtualizadoEm(null);
        preparar(model, titular);
        return repository.save(model);
    }
    @Transactional
    public Optional<AplicacaoFertilizante> update(Integer id, AplicacaoFertilizante model) { return update(id, model, acesso.atual()); }
    Optional<AplicacaoFertilizante> update(Integer id, AplicacaoFertilizante model, Usuario titular) {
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
    private void preparar(AplicacaoFertilizante model, Usuario titular) {
        acesso.validar(model.getPlantacao() != null && model.getPlantacao().getId() != null, "Selecione o cultivo.");
        var plantacao = plantacoes.findById(model.getPlantacao().getId(), titular).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cultivo não encontrado."));
        model.setPlantacao(plantacao);
        model.setTerreno(plantacao.getTerreno());
        acesso.validar(model.getFertilizante() != null && model.getFertilizante().getId() != null, "Selecione o produto.");
        model.setFertilizante(produtos.findById(model.getFertilizante().getId(), titular).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado.")));
        acesso.positivo(model.getAreaAplicacao(), "Área aplicada");
        acesso.validar(plantacao.getAreaPlantada() == null || model.getAreaAplicacao() <= plantacao.getAreaPlantada(), "Área aplicada excede a área do cultivo.");
        acesso.positivo(model.getQuantidadeUtilizada(), "Quantidade utilizada");
        acesso.texto(model.getUnidade(), "a unidade");
        acesso.validar(java.util.Set.of("kg", "g", "L", "mL").contains(model.getUnidade()), "Unidade inválida.");
        acesso.validar(model.getDataHoraAplicacao() != null, "Informe data e hora da aplicação.");
        acesso.validar(plantacao.getDataPlantio() == null || !model.getDataHoraAplicacao().toLocalDate().isBefore(plantacao.getDataPlantio()), "Aplicação não pode ocorrer antes do plantio.");
        acesso.validar(model.getFinalidade() != null && java.util.Set.of("PREVENCAO", "SUSPEITA", "OCORRENCIA", "NUTRICAO").contains(model.getFinalidade()), "Selecione a finalidade.");
        if (java.util.Set.of("SUSPEITA", "OCORRENCIA").contains(model.getFinalidade())) acesso.texto(model.getOcorrencia(), "a praga ou doença observada");
        model.setTecnico(acesso.atual());
    }
}
