package com.neo.neoagro.controllers;
import com.neo.neoagro.services.PreviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
@RestController @Profile("preview") @RequestMapping("/api/preview")
public class PreviewController {
    @Autowired private PreviewService service;
    @PostMapping("/exemplo") @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
    public void exemplo() { service.exemplo(); }
}
