package com.neo.neoagro.controllers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
public class AmbienteController {
    @Autowired private Environment environment;
    @GetMapping("/api/ambiente")
    public Map<String, Boolean> ambiente() { return Map.of("avaliacao", environment.acceptsProfiles(Profiles.of("preview"))); }
}
