package com.neo.neoagro.controllers;

import com.neo.neoagro.models.Fertilizante;
import com.neo.neoagro.services.FertilizanteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/fertilizantes")
public class FertilizanteController {

    @Autowired
    private FertilizanteService service;

    @GetMapping
    public List<Fertilizante> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Fertilizante> getById(@PathVariable Integer id) {
        return service.findById(id)
                   .map(ResponseEntity::ok)
                   .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Fertilizante create(@RequestBody Fertilizante model) {
        return service.create(model);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Fertilizante> update(@PathVariable Integer id, @RequestBody Fertilizante modelDetails) {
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
