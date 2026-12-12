package com.neo.neoagro.controllers;

import com.neo.neoagro.models.ConviteAcesso;
import com.neo.neoagro.services.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/convites")
public class ConviteAcessoController {
    @Autowired private ConviteAcessoService service;
    @Autowired private AdministracaoService administracao;
    public record Novo(@NotBlank @Email @Size(max=254) String email, @NotBlank String perfil, @Min(1) @Max(30) int dias) {}
    @GetMapping("/permissao") public Map<String, Boolean> permissao() { return Map.of("gerenciar", administracao.podeGerenciar()); }
    @GetMapping public List<ConviteAcesso> listar() { return service.listar(); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public ConviteAcessoService.Emitido gerar(@Valid @RequestBody Novo novo) { return service.gerar(novo.email(), novo.perfil(), novo.dias()); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revogar(@PathVariable Integer id) { service.revogar(id); }
}
