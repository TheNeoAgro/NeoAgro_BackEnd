package com.neo.neoagro;

import com.neo.neoagro.models.Usuario;
import com.neo.neoagro.services.AcessoService;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class SensorIotTests {
    @Autowired MockMvc mvc;
    @MockitoBean AcessoService acesso;
    static final AtomicInteger calls = new AtomicInteger();
    static final AtomicInteger upstreamStatus = new AtomicInteger(200);
    static final HttpServer upstream = startServer();

    static HttpServer startServer() {
        try {
            var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/api/", exchange -> {
                calls.incrementAndGet();
                boolean csv = exchange.getRequestURI().getPath().endsWith("exportar");
                String body = csv ? "id;temperatura;umidade\n1;24;40\n" : """
                        {"horas":24,"pagina":0,"paginas":1,"ultima":{"temperatura":24,"umidade":40},
                         "resumo":{"total":1},"registros":[],"pontos":[]}
                        """;
                byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", csv ? "text/csv;charset=UTF-8" : "application/json");
                exchange.sendResponseHeaders(upstreamStatus.get(), bytes.length);
                exchange.getResponseBody().write(bytes);
                exchange.close();
            });
            server.start();
            return server;
        } catch (Exception error) { throw new IllegalStateException(error); }
    }

    @DynamicPropertySource static void configuration(DynamicPropertyRegistry properties) {
        properties.add("neoagro.iot.base-url", () -> "http://127.0.0.1:" + upstream.getAddress().getPort());
        properties.add("neoagro.iot.owner-email", () -> "dono@example.test");
    }

    @BeforeEach void setup() {
        calls.set(0);
        upstreamStatus.set(200);
        var owner = new Usuario();
        owner.setEmail("dono@example.test");
        when(acesso.atual()).thenReturn(owner);
    }
    @AfterAll static void stopServer() { upstream.stop(0); }

    @Test void exigeSessaoExistenteParaConsultarEExportar() throws Exception {
        mvc.perform(get("/api/iot/painel")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/iot/exportar")).andExpect(status().isUnauthorized());
        assertThat(calls.get()).isZero();
    }

    @Test void somenteTitularConsultaEstacao() throws Exception {
        mvc.perform(get("/api/iot/painel").with(user("dono@example.test")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.ultima.temperatura").value(24))
                .andExpect(jsonPath("$.estacao").value("Estação 01"))
                .andExpect(header().string("Cache-Control", "no-store"));
        assertThat(calls.get()).isEqualTo(1);
    }

    @Test void outraContaNaoRecebeDadosMesmoInformandoDonoNaConsulta() throws Exception {
        var stranger = new Usuario();
        stranger.setEmail("outra@example.test");
        when(acesso.atual()).thenReturn(stranger);
        mvc.perform(get("/api/iot/painel?email=dono@example.test").with(user("outra@example.test")))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.message").value("Nenhuma estação de sensores está vinculada à sua conta."));
        mvc.perform(get("/api/iot/exportar").with(user("outra@example.test"))).andExpect(status().isNotFound());
        assertThat(calls.get()).isZero();
    }

    @Test void rejeitaFiltrosAntesDeConsultarEstacao() throws Exception {
        for (String query : new String[]{"horas=0", "horas=99999", "pagina=-1", "pagina=1000001", "horas=abc"}) {
            mvc.perform(get("/api/iot/painel?" + query).with(user("dono@example.test"))).andExpect(status().isBadRequest());
        }
        assertThat(calls.get()).isZero();
    }

    @Test void exportacaoMantemSessaoEConteudoCsv() throws Exception {
        mvc.perform(get("/api/iot/exportar?horas=168").with(user("dono@example.test")))
                .andExpect(status().isOk()).andExpect(content().contentType("text/csv;charset=UTF-8"))
                .andExpect(header().string("Content-Disposition", "attachment; filename=neoagro-sensores-168h.csv"))
                .andExpect(content().string("id;temperatura;umidade\n1;24;40\n"));
    }

    @Test void falhaExternaNaoViraDadoFalsoNemRedirecionaUsuario() throws Exception {
        upstreamStatus.set(503);
        mvc.perform(get("/api/iot/painel").with(user("dono@example.test")))
                .andExpect(status().isBadGateway()).andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.ultima").doesNotExist());
        upstreamStatus.set(302);
        mvc.perform(get("/api/iot/painel").with(user("dono@example.test"))).andExpect(status().isBadGateway());
    }
}
