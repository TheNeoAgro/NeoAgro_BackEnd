package com.neo.neoagro.controllers;

import com.neo.neoagro.models.Terreno;
import com.neo.neoagro.services.TerrenoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/terrenos")
public class TerrenoController {

    @Autowired
    private TerrenoService service;

    @GetMapping
    public List<Terreno> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Terreno> getById(@PathVariable Integer id) {
        return service.findById(id)
                   .map(ResponseEntity::ok)
                   .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Terreno create( @RequestBody Terreno terreno) {
        System.out.println("TERRENO RECEBIDO: " + terreno);
        return service.create(terreno);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Terreno> update(@PathVariable Integer id, @RequestBody Terreno modelDetails) {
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
