package com.neo.neoagro.controllers;

import com.neo.neoagro.models.Plantacao;
import com.neo.neoagro.services.PlantacaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/plantacoes")
public class PlantacaoController {

    @Autowired
    private PlantacaoService service;

    @GetMapping
    public List<Plantacao> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Plantacao> getById(@PathVariable Integer id) {
        return service.findById(id)
                   .map(ResponseEntity::ok)
                   .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Plantacao create(@RequestBody Plantacao model) {
        return service.create(model);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Plantacao> update(@PathVariable Integer id, @RequestBody Plantacao modelDetails) {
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
