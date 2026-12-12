package com.neo.neoagro.controllers;
import com.neo.neoagro.services.SensorOriginalService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/sensores/original")
public class SensorOriginalController {
 private final SensorOriginalService service;
 public SensorOriginalController(SensorOriginalService service){this.service=service;}
 public record Alteracao(String nome,Boolean visivel) { }
 @GetMapping public ResponseEntity<?> ler(){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.ler());}
 @PatchMapping public ResponseEntity<?> alterar(@RequestBody Alteracao p){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.atualizar(p.nome(),p.visivel()));}
}
