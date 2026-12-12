package com.neo.neoagro.controllers;
import com.neo.neoagro.services.SensoresService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/sensores")
public class SensoresController {
 private final SensoresService service;
 public SensoresController(SensoresService service){this.service=service;}
 public record Nome(String nome,String tipo) { public Nome(String nome){this(nome,null);} }
 @GetMapping public ResponseEntity<?> listar(){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.listar());}
 @PostMapping public ResponseEntity<?> criar(@RequestBody Nome pedido){return ResponseEntity.status(201).cacheControl(CacheControl.noStore()).body(service.criar(pedido.nome(),pedido.tipo()));}
 @PatchMapping("/{id}") public ResponseEntity<?> renomear(@PathVariable Integer id,@RequestBody Nome pedido){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.renomear(id,pedido.nome()));}
 @PostMapping("/{id}/chave") public ResponseEntity<?> renovarChave(@PathVariable Integer id){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.renovarChave(id));}
 @GetMapping("/arquivados") public ResponseEntity<?> arquivados(){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.arquivados());}
 @PostMapping("/{id}/restaurar") public ResponseEntity<?> restaurar(@PathVariable Integer id){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.restaurar(id));}
 @DeleteMapping("/{id}") public ResponseEntity<Void> excluir(@PathVariable Integer id){service.excluir(id);return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();}
 @PostMapping("/{id}/leituras") public ResponseEntity<Void> receber(@PathVariable Integer id,@RequestHeader(value="X-Sensor-Key",required=false) String chave,@RequestBody SensoresService.Entrada entrada){service.receber(id,chave,entrada);return ResponseEntity.status(201).cacheControl(CacheControl.noStore()).build();}
 @GetMapping("/{id}/painel") public ResponseEntity<?> painel(@PathVariable Integer id,@RequestParam(defaultValue="24") int horas,@RequestParam(defaultValue="0") int pagina){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.painelQualquer(id,horas,pagina));}
 @GetMapping("/{id}/exportar") public ResponseEntity<String> exportar(@PathVariable Integer id,@RequestParam(defaultValue="24") int horas){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(MediaType.parseMediaType("text/csv;charset=UTF-8")).header("Content-Disposition","attachment; filename=sensor-"+id+"-"+horas+"h.csv").body(service.csv(id,horas));}
}
