package com.neo.neoagro.controllers;

import com.neo.neoagro.models.Agrotoxico;
import com.neo.neoagro.services.AgrotoxicoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/agrotoxicos")
public class AgrotoxicoController {

    @Autowired
    private AgrotoxicoService service;

    @GetMapping
    public List<Agrotoxico> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Agrotoxico> getById(@PathVariable Integer id) {
        return service.findById(id)
                   .map(ResponseEntity::ok)
                   .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Agrotoxico create(@RequestBody Agrotoxico model) {
        return service.create(model);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Agrotoxico> update(@PathVariable Integer id, @RequestBody Agrotoxico modelDetails) {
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
