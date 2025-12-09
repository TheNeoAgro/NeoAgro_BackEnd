package com.neo.neoagro.controllers;

import com.neo.neoagro.models.AplicacaoFertilizante;
import com.neo.neoagro.services.AplicacaoFertilizanteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/aplicacoes-fertilizante")
public class AplicacaoFertilizanteController {

    @Autowired
    private AplicacaoFertilizanteService service;

    @GetMapping
    public List<AplicacaoFertilizante> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<AplicacaoFertilizante> getById(@PathVariable Integer id) {
        return service.findById(id)
                   .map(ResponseEntity::ok)
                   .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AplicacaoFertilizante create(@RequestBody AplicacaoFertilizante model) {
        return service.create(model);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AplicacaoFertilizante> update(@PathVariable Integer id, @RequestBody AplicacaoFertilizante modelDetails) {
        return service.update(id, modelDetails)
                   .map(ResponseEntity::ok)
                   .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        if (service.delete(id)) {
            return ResponseEntity.ok().<Void>build();
        }
        return ResponseEntity.notFound().build();
    }
}
