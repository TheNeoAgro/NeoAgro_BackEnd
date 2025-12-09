package com.neo.neoagro.services;

import com.neo.neoagro.models.Alerta;
import com.neo.neoagro.repositories.AlertaRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class AlertaService {

    @Autowired
    private AlertaRepository repository;

    public List<Alerta> findAll() {
        return repository.findAll();
    }

    public Optional<Alerta> findById(Integer id) {
        return repository.findById(id);
    }

    @Transactional
    public Alerta create(Alerta model) {
        return repository.save(model);
    }

    @Transactional
    public Optional<Alerta> update(Integer id, Alerta modelDetails) {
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
