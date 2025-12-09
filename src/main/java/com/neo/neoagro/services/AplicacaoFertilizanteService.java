package com.neo.neoagro.services;

import com.neo.neoagro.models.AplicacaoFertilizante;
import com.neo.neoagro.repositories.AplicacaoFertilizanteRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class AplicacaoFertilizanteService {

    @Autowired
    private AplicacaoFertilizanteRepository repository;

    public List<AplicacaoFertilizante> findAll() {
        return repository.findAll();
    }

    public Optional<AplicacaoFertilizante> findById(Integer id) {
        return repository.findById(id);
    }

    @Transactional
    public AplicacaoFertilizante create(AplicacaoFertilizante model) {
        return repository.save(model);
    }

    @Transactional
    public Optional<AplicacaoFertilizante> update(Integer id, AplicacaoFertilizante modelDetails) {
        return repository.findById(id)
                .map(existingModel -> {
                    // Copia as propriedades do modelDetails para o existingModel,
                    // ignorando o campo 'id' para evitar problemas de persistência.
                    BeanUtils.copyProperties(modelDetails, existingModel, "id");
                    return repository.save(existingModel);
                });
    }

    @Transactional
    public boolean delete(Integer id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return true;
        }
        return false;
    }
}
