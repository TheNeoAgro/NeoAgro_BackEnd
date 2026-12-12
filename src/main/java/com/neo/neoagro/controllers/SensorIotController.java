package com.neo.neoagro.controllers;

import com.fasterxml.jackson.databind.JsonNode;
import com.neo.neoagro.services.SensorIotService;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/iot")
public class SensorIotController {
    private final SensorIotService service;
    public SensorIotController(SensorIotService service) { this.service = service; }

    @GetMapping("/painel")
    public ResponseEntity<JsonNode> painel(@RequestParam(defaultValue = "24") int horas,
                                            @RequestParam(defaultValue = "0") int pagina) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.painel(horas, pagina));
    }

    @GetMapping("/exportar")
    public ResponseEntity<byte[]> exportar(@RequestParam(defaultValue = "24") int horas) {
        byte[] csv = service.exportar(horas);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .header("Content-Disposition", "attachment; filename=neoagro-sensores-" + horas + "h.csv")
                .body(csv);
    }
}
