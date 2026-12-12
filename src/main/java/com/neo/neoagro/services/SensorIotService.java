package com.neo.neoagro.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** Adaptador somente de leitura. Nao altera os cadastros nem o banco agricola. */
@Service
public class SensorIotService {
    private final AcessoService acesso;
    private final ObjectMapper json;
    private final URI baseUrl;
    private final String proprietario;
    private final String estacao;
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .followRedirects(HttpClient.Redirect.NEVER).build();

    public SensorIotService(AcessoService acesso, ObjectMapper json,
            @Value("${neoagro.iot.base-url:${NEOAGRO_IOT_BASE_URL:http://127.0.0.1:8081}}") String baseUrl,
            @Value("${neoagro.iot.owner-email:${NEOAGRO_IOT_OWNER_EMAIL:}}") String proprietario,
            @Value("${neoagro.iot.station-name:${NEOAGRO_IOT_STATION_NAME:Estação 01}}") String estacao) {
        this.acesso = acesso;
        this.json = json;
        this.baseUrl = URI.create(baseUrl.endsWith("/") ? baseUrl : baseUrl + "/");
        if (!Set.of("http", "https").contains(this.baseUrl.getScheme()) || this.baseUrl.getHost() == null
                || this.baseUrl.getRawUserInfo() != null || this.baseUrl.getRawQuery() != null
                || this.baseUrl.getRawFragment() != null) {
            throw new IllegalArgumentException("NEOAGRO_IOT_BASE_URL deve ser uma URL HTTP(S) sem credenciais, consulta ou fragmento.");
        }
        this.proprietario = proprietario.trim();
        this.estacao = estacao;
    }

    public JsonNode painel(int horas, int pagina) {
        autorizar(horas, pagina);
        byte[] body = consultar("api/painel?horas=" + horas + "&pagina=" + pagina, "application/json");
        try {
            JsonNode resposta = json.readTree(body);
            if (!(resposta instanceof ObjectNode objeto) || !objeto.has("resumo") || !objeto.has("registros")) {
                throw new IOException("Resposta inesperada");
            }
            objeto.put("estacao", estacao);
            return objeto;
        } catch (IOException erro) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "O serviço de sensores retornou uma resposta inválida.");
        }
    }

    public byte[] exportar(int horas) {
        autorizar(horas, 0);
        return consultar("api/leituras/exportar?horas=" + horas, "text/csv");
    }

    private void autorizar(int horas, int pagina) {
        // Reutiliza a sessao existente e verifica a titularidade ANTES de consultar o servico IoT.
        String email = acesso.atual().getEmail();
        if (proprietario.isBlank() || !proprietario.equalsIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhuma estação de sensores está vinculada à sua conta.");
        }
        if (!Set.of(1, 6, 24, 168).contains(horas) || pagina < 0 || pagina > 1000000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecione um período válido e uma página maior ou igual a zero.");
        }
    }

    private byte[] consultar(String caminho, String tipo) {
        // O endereco e configurado pelo operador. A requisicao do navegador nao define host ou URL.
        var request = HttpRequest.newBuilder(baseUrl.resolve(caminho))
                .timeout(Duration.ofSeconds(8)).header("Accept", tipo).GET().build();
        try {
            var response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() != 200 || !response.headers().firstValue("Content-Type").orElse("").startsWith(tipo)) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Não foi possível consultar o serviço de sensores.");
            }
            return response.body();
        } catch (IOException erro) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "O serviço de sensores está indisponível. Os demais módulos do NeoAgro continuam disponíveis.");
        } catch (InterruptedException erro) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "A consulta aos sensores foi interrompida.");
        }
    }
}
