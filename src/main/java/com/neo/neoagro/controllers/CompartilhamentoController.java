package com.neo.neoagro.controllers;

import com.fasterxml.jackson.databind.JsonNode;
import com.neo.neoagro.services.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/compartilhamentos")
public class CompartilhamentoController {
    @Autowired private CompartilhamentoService service;
    @Autowired private DadosCompartilhadosService dados;
    @GetMapping("/enviados")
    public List<CompartilhamentoService.Resumo> enviados() { return service.enviados(); }
    @GetMapping("/recebidos")
    public List<CompartilhamentoService.Resumo> recebidos() { return service.recebidos(); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public CompartilhamentoService.Resumo criar(@RequestBody CompartilhamentoService.Entrada entrada) { return service.criar(entrada); }
    @PostMapping("/{id}/revogar") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revogar(@PathVariable Integer id) { service.revogar(id); }
    @GetMapping("/{id}/dados/{modulo}")
    public List<Map<String, Object>> listar(@PathVariable Integer id, @PathVariable String modulo) { return dados.listar(id, modulo); }
    @GetMapping("/{id}/referencias/{modulo}/{origem}")
    public List<Map<String, Object>> referencias(@PathVariable Integer id, @PathVariable String modulo, @PathVariable String origem) { return dados.referencias(id, modulo, origem); }
    @PostMapping("/{id}/dados/{modulo}") @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> criarRegistro(@PathVariable Integer id, @PathVariable String modulo, @RequestBody JsonNode entrada) throws com.fasterxml.jackson.core.JsonProcessingException {
        return dados.salvar(id, modulo, null, entrada);
    }
    @PutMapping("/{id}/dados/{modulo}/{registroId}")
    public Map<String, Object> editarRegistro(@PathVariable Integer id, @PathVariable String modulo, @PathVariable Integer registroId, @RequestBody JsonNode entrada) throws com.fasterxml.jackson.core.JsonProcessingException {
        return dados.salvar(id, modulo, registroId, entrada);
    }
}
