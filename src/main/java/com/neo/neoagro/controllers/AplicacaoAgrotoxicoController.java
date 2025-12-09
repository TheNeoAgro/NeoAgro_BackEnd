package com.neo.neoagro.controllers;

import com.neo.neoagro.models.AplicacaoAgrotoxico;
import com.neo.neoagro.services.AplicacaoAgrotoxicoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/aplicacoes-agrotoxico")
public class AplicacaoAgrotoxicoController {

    @Autowired
    private AplicacaoAgrotoxicoService service;

    @GetMapping
    public List<AplicacaoAgrotoxico> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<AplicacaoAgrotoxico> getById(@PathVariable Integer id) {
        return service.findById(id)
                   .map(ResponseEntity::ok)
                   .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AplicacaoAgrotoxico create(@RequestBody AplicacaoAgrotoxico model) {
        return service.create(model);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AplicacaoAgrotoxico> update(@PathVariable Integer id, @RequestBody AplicacaoAgrotoxico modelDetails) {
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
