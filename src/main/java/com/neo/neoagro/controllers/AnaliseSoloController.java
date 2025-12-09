package com.neo.neoagro.controllers;

import com.neo.neoagro.models.AnaliseSolo;
import com.neo.neoagro.services.AnaliseSoloService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/analises-solo")
public class AnaliseSoloController {

    @Autowired
    private AnaliseSoloService service;

    @GetMapping
    public List<AnaliseSolo> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<AnaliseSolo> getById(@PathVariable Integer id) {
        return service.findById(id)
                   .map(ResponseEntity::ok)
                   .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AnaliseSolo create(@RequestBody AnaliseSolo model) {
        return service.create(model);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AnaliseSolo> update(@PathVariable Integer id, @RequestBody AnaliseSolo modelDetails) {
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
