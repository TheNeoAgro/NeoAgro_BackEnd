package com.neo.neoagro;
import com.fasterxml.jackson.databind.*;
import com.neo.neoagro.models.Usuario;
import com.neo.neoagro.repositories.UsuarioRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import java.util.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.assertj.core.api.Assertions.*;
@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class SensoresTests {
 @Autowired MockMvc mvc; @Autowired ObjectMapper json; @Autowired UsuarioRepository usuarios;
 String dono, outro;
 @BeforeEach void contas(){dono=UUID.randomUUID()+"@example.test";outro=UUID.randomUUID()+"@example.test";for(String email:List.of(dono,outro)){Usuario u=new Usuario();u.setNome("Teste");u.setEmail(email);u.setSenha("hash");usuarios.save(u);}}
 @Test void sensoresIsoladosEChavesIndependentes() throws Exception {
  var resposta=mvc.perform(post("/api/sensores").with(user(dono)).with(csrf()).contentType("application/json").content("{\"nome\":\"Estufa A\"}"))
    .andExpect(status().isCreated()).andExpect(jsonPath("$.nome").value("Estufa A")).andReturn();
  JsonNode criado=json.readTree(resposta.getResponse().getContentAsString());int id=criado.get("id").asInt();String chave=criado.get("chave").asText();
  assertThat(chave).hasSize(43);assertThat(criado.get("endpoint").asText()).isEqualTo("/api/sensores/"+id+"/leituras");
  mvc.perform(get("/api/sensores").with(user(outro))).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
  mvc.perform(get("/api/sensores/"+id+"/painel").with(user(outro))).andExpect(status().isNotFound());
  mvc.perform(patch("/api/sensores/"+id).with(user(outro)).with(csrf()).contentType("application/json").content("{\"nome\":\"Invasão\"}"))
    .andExpect(status().isNotFound());
  mvc.perform(post("/api/sensores/"+id+"/leituras").contentType("application/json").content("{\"temperatura\":24,\"umidade\":40}"))
    .andExpect(status().isUnauthorized());
  mvc.perform(post("/api/sensores/"+id+"/leituras").header("X-Sensor-Key",chave).contentType("application/json").content("{\"temperatura\":24,\"umidade\":40}"))
    .andExpect(status().isCreated());
  mvc.perform(get("/api/sensores/"+id+"/painel").with(user(dono))).andExpect(status().isOk()).andExpect(jsonPath("$.resumo.total").value(1)).andExpect(jsonPath("$.ultima.temperatura").value(24.0));
  mvc.perform(patch("/api/sensores/"+id).with(user(dono)).with(csrf()).contentType("application/json").content("{\"nome\":\"Estufa Norte\"}"))
    .andExpect(status().isOk()).andExpect(jsonPath("$.nome").value("Estufa Norte"));
  mvc.perform(get("/api/sensores/"+id+"/painel").with(user(dono))).andExpect(jsonPath("$.estacao").value("Estufa Norte"));
  mvc.perform(get("/api/sensores/"+id+"/exportar").with(user(dono))).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("24.0,40.0")));
 }
 @Test void cadastroExigeSessaoECsrf() throws Exception {
  mvc.perform(post("/api/sensores").contentType("application/json").content("{\"nome\":\"X\"}")).andExpect(status().isForbidden());
  mvc.perform(post("/api/sensores").with(user(dono)).contentType("application/json").content("{\"nome\":\"X\"}")).andExpect(status().isForbidden());
 }
 @Test void tiposMeteorologicosERotacaoDeChave() throws Exception {
  JsonNode chuva=json.readTree(mvc.perform(post("/api/sensores").with(user(dono)).with(csrf()).contentType("application/json").content("{\"nome\":\"Chuva\",\"tipo\":\"PLUVIOMETRO\"}"))
    .andExpect(status().isCreated()).andExpect(jsonPath("$.tipo").value("PLUVIOMETRO")).andReturn().getResponse().getContentAsString());
  int id=chuva.get("id").asInt();String antiga=chuva.get("chave").asText();
  mvc.perform(post("/api/sensores/"+id+"/leituras").header("X-Sensor-Key",antiga).contentType("application/json").content("{\"chuva_intervalo_mm\":2.5,\"chuva_total_mm\":15.0}"))
    .andExpect(status().isCreated());
  mvc.perform(get("/api/sensores/"+id+"/painel").with(user(dono))).andExpect(status().isOk()).andExpect(jsonPath("$.ultima.chuva_intervalo_mm").value(2.5)).andExpect(jsonPath("$.ultima.chuva_total_mm").value(15.0));
  mvc.perform(get("/api/sensores/"+id+"/exportar").with(user(dono))).andExpect(content().string(org.hamcrest.Matchers.containsString("chuva_intervalo_mm")));
  mvc.perform(post("/api/sensores/"+id+"/chave").with(user(outro)).with(csrf())).andExpect(status().isNotFound());
  JsonNode renovada=json.readTree(mvc.perform(post("/api/sensores/"+id+"/chave").with(user(dono)).with(csrf())).andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
  String nova=renovada.get("chave").asText();assertThat(nova).isNotEqualTo(antiga).hasSize(43);
  mvc.perform(post("/api/sensores/"+id+"/leituras").header("X-Sensor-Key",antiga).contentType("application/json").content("{\"chuva_intervalo_mm\":1,\"chuva_total_mm\":16}"))
    .andExpect(status().isUnauthorized());
  mvc.perform(post("/api/sensores/"+id+"/leituras").header("X-Sensor-Key",nova).contentType("application/json").content("{\"chuva_intervalo_mm\":1,\"chuva_total_mm\":16}"))
    .andExpect(status().isCreated());
  JsonNode vento=json.readTree(mvc.perform(post("/api/sensores").with(user(dono)).with(csrf()).contentType("application/json").content("{\"nome\":\"Anemômetro\",\"tipo\":\"VENTO\"}"))
    .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
  int ventoId=vento.get("id").asInt();
  mvc.perform(post("/api/sensores/"+ventoId+"/leituras").header("X-Sensor-Key",vento.get("chave").asText()).contentType("application/json").content("{\"velocidade_vento_ms\":4.2}"))
    .andExpect(status().isCreated());
  mvc.perform(get("/api/sensores/"+ventoId+"/painel").with(user(dono))).andExpect(jsonPath("$.ultima.velocidade_vento_ms").value(4.2));
 }
}
