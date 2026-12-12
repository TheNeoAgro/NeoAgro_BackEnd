package com.neo.neoagro;
import com.fasterxml.jackson.databind.*;
import com.neo.neoagro.repositories.UsuarioRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.*;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class FluxoAgricolaTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UsuarioRepository usuarios;
    @Autowired com.neo.neoagro.repositories.ConviteAcessoRepository convites;
    String email;
    MockHttpSession session;
    @BeforeEach void conta() throws Exception {
        email = UUID.randomUUID() + "@example.test";
        String codigo = UUID.randomUUID().toString().replace("-", "") + "abcdefghijk";
        var convite = new com.neo.neoagro.models.ConviteAcesso();
        convite.setEmail(email);
        convite.setPerfil("AGRICULTOR");
        convite.setCodigoHash(com.neo.neoagro.services.ConviteAcessoService.hash(codigo));
        convite.setCriadoEm(java.time.Instant.now());
        convite.setExpiraEm(java.time.Instant.now().plusSeconds(3600));
        convites.save(convite);
        mvc.perform(post("/api/auth/register").with(csrf()).contentType("application/json")
            .content(json.writeValueAsString(Map.of("nome", "Produtor Teste", "email", email, "senha", "SenhaTeste123!", "codigoAcesso", codigo, "termosAceitos", true))))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.senha").doesNotExist());
        session = (MockHttpSession) mvc.perform(post("/api/auth/login").with(csrf()).contentType("application/json")
            .content(json.writeValueAsString(Map.of("email", email, "senha", "SenhaTeste123!"))))
            .andExpect(status().isOk()).andReturn().getRequest().getSession();
    }
    JsonNode criar(String path, Object body) throws Exception {
        return json.readTree(mvc.perform(post(path).session(session).with(csrf()).contentType("application/json").content(json.writeValueAsString(body)))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
    }
    JsonNode terreno() throws Exception { return criar("/api/terrenos", Map.of("apelido", "Talhão Norte", "areaTotal", 10000, "latitude", -24.95, "longitude", -53.45)); }
    @Test void exigeAutenticacaoECsrf() throws Exception {
        mvc.perform(get("/api/terrenos")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/terrenos").session(session).contentType("application/json").content("{}"))
            .andExpect(status().isForbidden());
    }
    @Test void senhaNaoEArmazenadaNemExpostaEmTexto() throws Exception {
        assertThat(usuarios.findByEmailIgnoreCase(email).orElseThrow().getSenha()).startsWith("$2a$").isNotEqualTo("SenhaTeste123!");
        mvc.perform(get("/api/auth/me").session(session)).andExpect(jsonPath("$.senha").doesNotExist());
        mvc.perform(post("/api/auth/login").with(csrf()).contentType("application/json")
            .content(json.writeValueAsString(Map.of("email", email, "senha", "incorreta")))).andExpect(status().isUnauthorized());
    }
    @Test void isolaDadosEntreAgricultores() throws Exception {
        var t = terreno();
        var primeira = session;
        conta();
        mvc.perform(get("/api/terrenos").session(session)).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/terrenos/" + t.get("id").asInt()).session(session)).andExpect(status().isNotFound());
        mvc.perform(delete("/api/terrenos/" + t.get("id").asInt()).session(session).with(csrf())).andExpect(status().isNotFound());
        mvc.perform(put("/api/terrenos/" + t.get("id").asInt()).session(session).with(csrf()).contentType("application/json").content(t.toString())).andExpect(status().isNotFound());
        mvc.perform(get("/api/terrenos").session(primeira)).andExpect(jsonPath("$.length()").value(1));
    }
    @Test void cultivoAplicacaoEColheitaSeguemOMesmoTerreno() throws Exception {
        var terreno = terreno();
        var semente = criar("/api/sementes", Map.of("nome", "Soja", "variedades", "Teste"));
        var cultivo = criar("/api/plantacoes", Map.of("terreno", Map.of("id", terreno.get("id").asInt()), "semente", Map.of("id", semente.get("id").asInt()), "tipoCultivo", "Soja", "areaPlantada", 5000, "dataPlantio", "2026-01-01"));
        var produto = criar("/api/fertilizantes", Map.of("nome", "NPK"));
        var aplicacao = criar("/api/aplicacoes-fertilizante", Map.of("plantacao", Map.of("id", cultivo.get("id").asInt()), "fertilizante", Map.of("id", produto.get("id").asInt()), "areaAplicacao", 4000, "quantidadeUtilizada", 20, "unidade", "kg", "finalidade", "NUTRICAO", "dataHoraAplicacao", "2026-01-10T10:00:00", "terreno", Map.of("id", 999999)));
        assertThat(aplicacao.at("/terreno/id")).isEqualTo(terreno.get("id"));
        assertThat(aplicacao.toString()).doesNotContain("senha", email);
        var colheita = criar("/api/colheitas", Map.of("plantacao", Map.of("id", cultivo.get("id").asInt()), "dataColheita", "2026-05-01", "quantidadeTotalColhida", 1000, "umidadeGrao", 12));
        assertThat(colheita.at("/terreno/id")).isEqualTo(terreno.get("id"));
        var outroTerreno = terreno();
        var transferido = cultivo.deepCopy();
        ((com.fasterxml.jackson.databind.node.ObjectNode) transferido).set("terreno", outroTerreno);
        mvc.perform(put("/api/plantacoes/" + cultivo.get("id").asInt()).session(session).with(csrf()).contentType("application/json")
            .content(transferido.toString())).andExpect(status().isBadRequest());
        mvc.perform(delete("/api/terrenos/" + terreno.get("id").asInt()).session(session).with(csrf())).andExpect(status().isConflict());
    }
    @Test void rejeitaCoordenadasEPermissoesForjadas() throws Exception {
        mvc.perform(post("/api/terrenos").session(session).with(csrf()).contentType("application/json").content("{\"apelido\":\"Inválido\",\"areaTotal\":10,\"latitude\":91,\"longitude\":0}"))
            .andExpect(status().isBadRequest());
        mvc.perform(get("/api/roles").session(session)).andExpect(status().isForbidden());
        var usuario = usuarios.findByEmailIgnoreCase(email).orElseThrow();
        mvc.perform(put("/api/usuarios/" + usuario.getId()).session(session).with(csrf()).contentType("application/json")
            .content("{\"nome\":\"Nome editado\",\"perfil\":\"ADMIN\",\"senha\":\"forjada\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.perfil").value("AGRICULTOR"));
        assertThat(usuarios.findByEmailIgnoreCase(email).orElseThrow().getSenha()).startsWith("$2a$");
    }
    @Test void logoutEncerraSessao() throws Exception {
        mvc.perform(post("/api/auth/logout").session(session).with(csrf())).andExpect(status().isNoContent());
        assertThat(session.isInvalid()).isTrue();
    }
    @Test void naoPermiteVincularSementeDeOutroUsuario() throws Exception {
        var sementeAlheia = criar("/api/sementes", Map.of("nome", "Semente privada"));
        conta();
        var meuTerreno = terreno();
        mvc.perform(post("/api/plantacoes").session(session).with(csrf()).contentType("application/json")
            .content(json.writeValueAsString(Map.of("terreno", Map.of("id", meuTerreno.get("id").asInt()),
                "semente", Map.of("id", sementeAlheia.get("id").asInt()), "tipoCultivo", "Soja", "areaPlantada", 100, "dataPlantio", "2026-01-01"))))
            .andExpect(status().isNotFound());
    }
}
