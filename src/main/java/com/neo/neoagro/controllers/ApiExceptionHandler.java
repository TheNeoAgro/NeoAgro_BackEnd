package com.neo.neoagro.controllers;

import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<?> status(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode()).body(Map.of("message", ex.getReason() == null ? "Operação não permitida." : ex.getReason()));
    }
    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<?> authentication(AuthenticationException ex) {
        return ResponseEntity.status(401).body(Map.of("message", "E-mail ou senha incorretos."));
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<?> validation(MethodArgumentNotValidException ex) {
        return ResponseEntity.badRequest().body(Map.of("message", ex.getBindingResult().getFieldErrors().stream()
            .map(error -> error.getDefaultMessage()).findFirst().orElse("Revise os campos informados.")));
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<?> conflict(DataIntegrityViolationException ex) {
        return ResponseEntity.status(409).body(Map.of("message", "Existe um cadastro com esses dados ou registros vinculados impedem a exclusão."));
    }
    @ExceptionHandler({org.springframework.http.converter.HttpMessageNotReadableException.class, com.fasterxml.jackson.core.JsonProcessingException.class})
    ResponseEntity<?> invalidBody(Exception ex) {
        return ResponseEntity.badRequest().body(Map.of("message", "Dados inválidos. Revise números, datas e campos obrigatórios."));
    }
}
