package com.neo.neoagro.services;

import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.*;
import static org.springframework.http.HttpStatus.TOO_MANY_REQUESTS;

@Component
public class RecuperacaoLimite {
    private record Janela(Instant inicio, int quantidade) { }
    private final Map<String, Janela> janelas = new HashMap<>();
    public synchronized void verificar(String chave, int limite) {
        Instant agora = Instant.now();
        janelas.entrySet().removeIf(e -> e.getValue().inicio().plusSeconds(900).isBefore(agora));
        Janela janela = janelas.getOrDefault(chave, new Janela(agora, 0));
        if (janela.quantidade() >= limite || (!janelas.containsKey(chave) && janelas.size() >= 4096))
            throw new ResponseStatusException(TOO_MANY_REQUESTS, "Muitas tentativas. Aguarde 15 minutos antes de tentar novamente.");
        janelas.put(chave, new Janela(janela.inicio(), janela.quantidade() + 1));
    }
}
