package com.neo.neoagro.controllers;

import com.neo.neoagro.models.Colheita;
import com.neo.neoagro.services.ColheitaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/colheitas")
public class ColheitaController {

    @Autowired
    private ColheitaService service;

    @GetMapping
    public List<Colheita> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Colheita> getById(@PathVariable Integer id) {
        return service.findById(id)
                   .map(ResponseEntity::ok)
                   .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Colheita create(@RequestBody Colheita model) {
        return service.create(model);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Colheita> update(@PathVariable Integer id, @RequestBody Colheita modelDetails) {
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
