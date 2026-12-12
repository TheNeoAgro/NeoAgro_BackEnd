package com.neo.neoagro;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.neo.neoagro.models.Usuario;
import com.neo.neoagro.repositories.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import java.time.Instant;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class CompartilhamentoTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UsuarioRepository usuarios;
    @Autowired CompartilhamentoRepository compartilhamentos;
    Usuario produtor, agronomo, outro;
    JsonNode terreno, terreno2, semente, cultivo, cultivo2, colheita;
    @BeforeEach void preparar() throws Exception {
        produtor = conta("AGRICULTOR"); agronomo = conta("AGRONOMO"); outro = conta("AGRICULTOR");
        terreno = criar(produtor, "/api/terrenos", Map.of("apelido", "Norte", "areaTotal", 10000, "latitude", -24, "longitude", -53, "registroCartorio", "DOC-PRIVADO"));
        terreno2 = criar(produtor, "/api/terrenos", Map.of("apelido", "Sul", "areaTotal", 10000, "latitude", -25, "longitude", -54));
        semente = criar(produtor, "/api/sementes", Map.of("nome", "Soja", "numeroRenasem", "PRIVADO-" + produtor.getId()));
        cultivo = criar(produtor, "/api/plantacoes", Map.of("terreno", ref(terreno), "semente", ref(semente), "tipoCultivo", "Soja", "dataPlantio", "2026-01-01", "areaPlantada", 5000, "insumoUtilizado", "INSUMO-PRIVADO"));
        cultivo2 = criar(produtor, "/api/plantacoes", Map.of("terreno", ref(terreno2), "semente", ref(semente), "tipoCultivo", "Milho", "dataPlantio", "2026-01-01", "areaPlantada", 5000));
        colheita = criar(produtor, "/api/colheitas", colheita(cultivo, "2026-05-01"));
        criar(produtor, "/api/colheitas", colheita(cultivo, "2026-04-30"));
        criar(produtor, "/api/colheitas", colheita(cultivo, "2026-06-01"));
        criar(produtor, "/api/colheitas", colheita(cultivo2, "2026-05-01"));
    }
    Usuario conta(String perfil) {
        var u = new Usuario(); u.setNome(perfil + " Teste"); u.setEmail(UUID.randomUUID() + "@example.test");
        u.setSenha("hash-nao-utilizado-no-mock"); u.setPerfil(perfil); return usuarios.save(u);
    }
    Map<String, Integer> ref(JsonNode n) { return Map.of("id", n.path("id").asInt()); }
    Map<String, Object> colheita(JsonNode cultivo, String data) { return Map.of("plantacao", ref(cultivo), "dataColheita", data, "quantidadeTotalColhida", 1000); }
    ResultActions call(Usuario u, MockHttpServletRequestBuilder req, Object body) throws Exception {
        req.with(user(u.getEmail())).with(csrf());
        if (body != null) req.contentType("application/json").content(json.writeValueAsString(body));
        return mvc.perform(req);
    }
    JsonNode criar(Usuario u, String path, Object body) throws Exception {
        return json.readTree(call(u, post(path), body).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
    }
    Map<String, Object> entrada(String permissao, Set<String> modulos) {
        var input = new HashMap<String, Object>(); input.put("emailAgronomo", agronomo.getEmail()); input.put("permissao", permissao);
        input.put("modulos", modulos); input.put("terrenos", Set.of(terreno.path("id").asInt())); input.put("todosTerrenos", false);
        input.put("inicioRegistros", "2026-05-01"); input.put("fimRegistros", "2026-05-31"); input.put("expiraEm", Instant.now().plusSeconds(3600).toString());
        return input;
    }
    int compartilhar(String permissao, Set<String> modulos) throws Exception {
        return criar(produtor, "/api/compartilhamentos", entrada(permissao, modulos)).path("id").asInt();
    }
    String path(int id, String modulo) { return "/api/compartilhamentos/" + id + "/dados/" + modulo; }

    @Test void consultaFiltraTerrenoPeriodoEProtegeRelacionamentos() throws Exception {
        int id = compartilhar("CONSULTAR", Set.of("colheitas"));
        var response = call(agronomo, get(path(id, "colheitas")), null).andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].id").value(colheita.path("id").asInt()))
            .andReturn().getResponse().getContentAsString();
        assertThat(response).doesNotContain("DOC-PRIVADO", "RENASEM-PRIVADO", "INSUMO-PRIVADO", "latitude", "senha", produtor.getEmail(), "dataPlantio");
        call(agronomo, get(path(id, "terrenos")), null).andExpect(status().isForbidden());
        call(agronomo, post(path(id, "colheitas")), colheita(cultivo, "2026-05-02")).andExpect(status().isForbidden());
        call(agronomo, put(path(id, "colheitas") + "/" + colheita.path("id").asInt()), colheita).andExpect(status().isForbidden());
        call(agronomo, get("/api/compartilhamentos/"+id+"/referencias/colheitas/plantacoes"), null).andExpect(status().isForbidden());
        call(agronomo, get("/api/colheitas"), null).andExpect(jsonPath("$.length()").value(0));
        call(agronomo, get("/api/colheitas/" + colheita.path("id").asInt()), null).andExpect(status().isNotFound());
    }
    @Test void edicaoRespeitaEscopoAnteriorENovoSemTransferirTitularidade() throws Exception {
        int id = compartilhar("EDITAR", Set.of("colheitas"));
        var salvo = criar(agronomo, path(id, "colheitas"), colheita(cultivo, "2026-05-31"));
        call(produtor, get("/api/colheitas/"+salvo.path("id").asInt()), null).andExpect(status().isOk());
        call(agronomo, get("/api/colheitas/"+salvo.path("id").asInt()), null).andExpect(status().isNotFound());
        call(agronomo, put(path(id, "colheitas")+"/"+salvo.path("id").asInt()), colheita(cultivo, "2026-05-15")).andExpect(status().isOk());
        call(agronomo, put(path(id, "colheitas")+"/"+salvo.path("id").asInt()), colheita(cultivo2, "2026-05-15")).andExpect(status().isForbidden());
        call(agronomo, put(path(id, "colheitas")+"/"+salvo.path("id").asInt()), colheita(cultivo, "2026-06-01")).andExpect(status().isForbidden());
        var antiga = criar(produtor, "/api/colheitas", colheita(cultivo, "2026-04-01"));
        call(agronomo, put(path(id, "colheitas")+"/"+antiga.path("id").asInt()), colheita(cultivo, "2026-05-15")).andExpect(status().isNotFound());
        call(agronomo, delete(path(id, "colheitas")+"/"+salvo.path("id").asInt()), null).andExpect(status().isMethodNotAllowed());
        call(agronomo, get("/api/compartilhamentos/"+id+"/referencias/colheitas/plantacoes"), null)
            .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].dataPlantio").doesNotExist());
        call(agronomo, get("/api/compartilhamentos/"+id+"/referencias/colheitas/agrotoxicos"), null).andExpect(status().isNotFound());
    }
    @Test void revogacaoEExpiracaoBloqueiamProximasOperacoes() throws Exception {
        int id = compartilhar("EDITAR", Set.of("colheitas"));
        call(outro, post("/api/compartilhamentos/"+id+"/revogar"), null).andExpect(status().isNotFound());
        call(produtor, post("/api/compartilhamentos/"+id+"/revogar"), null).andExpect(status().isNoContent());
        call(agronomo, get(path(id, "colheitas")), null).andExpect(status().isNotFound());
        call(agronomo, post(path(id, "colheitas")), colheita(cultivo, "2026-05-02")).andExpect(status().isNotFound());
        int expirado = compartilhar("EDITAR", Set.of("colheitas"));
        var entity = compartilhamentos.findById(expirado).orElseThrow(); entity.setExpiraEm(Instant.now().minusSeconds(1)); compartilhamentos.save(entity);
        call(agronomo, get(path(expirado, "colheitas")), null).andExpect(status().isNotFound());
        call(agronomo, get("/api/compartilhamentos/recebidos"), null).andExpect(jsonPath("$.length()").value(0));
    }
    @Test void naoPermiteCompartilhamentoForjadoOuTerceiros() throws Exception {
        int id = compartilhar("CONSULTAR", Set.of("colheitas"));
        call(outro, get(path(id, "colheitas")), null).andExpect(status().isNotFound());
        call(conta("AGRONOMO"), get(path(id, "colheitas")), null).andExpect(status().isNotFound());
        var input = entrada("EDITAR", Set.of("colheitas"));
        call(outro, post("/api/compartilhamentos"), input).andExpect(status().isBadRequest());
        call(agronomo, post("/api/compartilhamentos"), input).andExpect(status().isBadRequest());
        input.put("fimRegistros", "2026-04-01");
        call(produtor, post("/api/compartilhamentos"), input).andExpect(status().isBadRequest());
        input.put("fimRegistros", "2026-05-31"); input.put("expiraEm", Instant.now().minusSeconds(1).toString());
        call(produtor, post("/api/compartilhamentos"), input).andExpect(status().isBadRequest());
    }
    @Test void multiplosAgricultoresContinuamSeparados() throws Exception {
        int primeiro = compartilhar("CONSULTAR", Set.of("colheitas"));
        var input = entrada("CONSULTAR", Set.of("colheitas")); input.put("todosTerrenos", true); input.put("terrenos", Set.of());
        int segundo = criar(outro, "/api/compartilhamentos", input).path("id").asInt();
        call(agronomo, get("/api/compartilhamentos/recebidos"), null).andExpect(jsonPath("$.length()").value(2));
        call(agronomo, get(path(primeiro,"colheitas")), null).andExpect(jsonPath("$.length()").value(1));
        call(agronomo, get(path(segundo,"colheitas")), null).andExpect(jsonPath("$.length()").value(0));
    }
    @Test void reutilizaValidacoesDeTodosOsCadastrosEAtribuiAutoria() throws Exception {
        var input = entrada("EDITAR", com.neo.neoagro.services.CompartilhamentoService.MODULOS);
        input.remove("inicioRegistros"); input.remove("fimRegistros"); input.put("todosTerrenos", true); input.put("terrenos", Set.of());
        int id = criar(produtor, "/api/compartilhamentos", input).path("id").asInt();
        var novoTerreno = criar(agronomo, path(id,"terrenos"), Map.of("apelido","Novo", "areaTotal",10000,"latitude",-24,"longitude",-53));
        var novaSemente = criar(agronomo,path(id,"sementes"),Map.of("nome","Milho"));
        var fertilizante = criar(agronomo,path(id,"fertilizantes"),Map.of("nome","NPK"));
        var agrotoxico = criar(agronomo,path(id,"agrotoxicos"),Map.of("nomeComercial","Produto teste"));
        var novoCultivo = criar(agronomo,path(id,"plantacoes"),Map.of("terreno",ref(novoTerreno),"semente",ref(novaSemente),"tipoCultivo","Milho","areaPlantada",1000,"dataPlantio","2026-01-01"));
        var payload = new HashMap<String,Object>(); payload.put("plantacao",ref(novoCultivo)); payload.put("areaAplicacao",500); payload.put("quantidadeUtilizada",10); payload.put("unidade","kg"); payload.put("dataHoraAplicacao","2026-02-01T10:00:00"); payload.put("finalidade","PREVENCAO");
        payload.put("fertilizante",ref(fertilizante));
        var app = criar(agronomo,path(id,"aplicacoes-fertilizante"),payload);
        payload.remove("fertilizante"); payload.put("agrotoxico",ref(agrotoxico));
        criar(agronomo,path(id,"aplicacoes-agrotoxico"),payload);
        criar(agronomo,path(id,"analises-solo"),Map.of("terreno",ref(novoTerreno),"dataAnalise","2026-01-01","ph",6));
        for(String modulo : com.neo.neoagro.services.CompartilhamentoService.MODULOS) call(agronomo,get(path(id,modulo)),null).andExpect(status().isOk());
        call(produtor,get("/api/terrenos/"+novoTerreno.path("id").asInt()),null).andExpect(status().isOk());
        var bad = (ObjectNode)novoCultivo.deepCopy(); bad.put("areaPlantada",20000);
        call(agronomo,put(path(id,"plantacoes")+"/"+novoCultivo.path("id").asInt()),bad).andExpect(status().isBadRequest());
        call(agronomo,post(path(id,"colheitas")),Map.of("plantacao",ref(novoCultivo),"dataColheita","data-invalida","quantidadeTotalColhida",10)).andExpect(status().isBadRequest());
    }
    @Test void terrenoSelecionadoNaoPermiteCriarNovoNemRelacionarCultivoAlheio() throws Exception {
        int id = compartilhar("EDITAR", Set.of("terrenos", "colheitas"));
        call(agronomo,post(path(id,"terrenos")),Map.of("apelido","Novo","areaTotal",100,"latitude",-24,"longitude",-53)).andExpect(status().isForbidden());
        var ownTerrain = criar(agronomo,"/api/terrenos",Map.of("apelido","Privado","areaTotal",100,"latitude",-24,"longitude",-53));
        var ownSeed = criar(agronomo,"/api/sementes",Map.of("nome","Semente"));
        var ownCrop = criar(agronomo,"/api/plantacoes",Map.of("terreno",ref(ownTerrain),"semente",ref(ownSeed),"tipoCultivo","Soja","areaPlantada",50,"dataPlantio","2026-01-01"));
        call(agronomo,post(path(id,"colheitas")),colheita(ownCrop,"2026-05-01")).andExpect(status().isNotFound());
    }
}
