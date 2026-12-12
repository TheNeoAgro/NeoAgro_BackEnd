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
import static org.hamcrest.Matchers.*;
@SpringBootTest(properties="neoagro.iot.owner-email=original@example.test") @AutoConfigureMockMvc @ActiveProfiles("test")
class SensorActionsTests {
 @Autowired MockMvc mvc;@Autowired ObjectMapper json;@Autowired UsuarioRepository usuarios;
 void conta(String email){Usuario u=new Usuario();u.setNome("Teste");u.setEmail(email);u.setSenha("hash");usuarios.save(u);}
 @Test void exclusaoSuspendeChaveEPermiteRestaurarHistorico() throws Exception {
  String dono=UUID.randomUUID()+"@example.test",outro=UUID.randomUUID()+"@example.test";conta(dono);conta(outro);
  JsonNode criado=json.readTree(mvc.perform(post("/api/sensores").with(user(dono)).with(csrf()).contentType("application/json").content("{\"nome\":\"Casa\"}"))
   .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());int id=criado.get("id").asInt();String chave=criado.get("chave").asText();
  mvc.perform(post("/api/sensores/"+id+"/leituras").header("X-Sensor-Key",chave).contentType("application/json").content("{\"temperatura\":24,\"umidade\":40}")).andExpect(status().isCreated());
  mvc.perform(delete("/api/sensores/"+id).with(user(outro)).with(csrf())).andExpect(status().isNotFound());
  mvc.perform(delete("/api/sensores/"+id).with(user(dono)).with(csrf())).andExpect(status().isNoContent());
  mvc.perform(get("/api/sensores").with(user(dono))).andExpect(jsonPath("$.length()").value(0));
  mvc.perform(get("/api/sensores/arquivados").with(user(dono))).andExpect(jsonPath("$[0].id").value(id));
  mvc.perform(get("/api/sensores/"+id+"/painel").with(user(dono))).andExpect(status().isNotFound());
  mvc.perform(post("/api/sensores/"+id+"/leituras").header("X-Sensor-Key",chave).contentType("application/json").content("{\"temperatura\":24,\"umidade\":40}")).andExpect(status().isUnauthorized());
  mvc.perform(post("/api/sensores/"+id+"/restaurar").with(user(outro)).with(csrf())).andExpect(status().isNotFound());
  mvc.perform(post("/api/sensores/"+id+"/restaurar").with(user(dono)).with(csrf())).andExpect(status().isOk());
  mvc.perform(get("/api/sensores/"+id+"/painel").with(user(dono))).andExpect(jsonPath("$.resumo.total").value(1));
 }
 @Test void estacaoOriginalPodeSerRenomeadaEOcultadaSemExcluirLeituras() throws Exception {
  String dono="original@example.test";if(!usuarios.existsByEmailIgnoreCase(dono))conta(dono);if(!usuarios.existsByEmailIgnoreCase("outro@example.test"))conta("outro@example.test");
  mvc.perform(get("/api/sensores/original").with(user(dono))).andExpect(status().isOk()).andExpect(jsonPath("$.visivel").value(true));
  mvc.perform(patch("/api/sensores/original").with(user(dono)).with(csrf()).contentType("application/json").content("{\"nome\":\"Estufa antiga\",\"visivel\":false}"))
   .andExpect(status().isOk()).andExpect(jsonPath("$.nome").value("Estufa antiga")).andExpect(jsonPath("$.visivel").value(false));
  mvc.perform(get("/api/sensores/original").with(user("outro@example.test"))).andExpect(status().isNotFound());
  mvc.perform(patch("/api/sensores/original").with(user(dono)).with(csrf()).contentType("application/json").content("{\"visivel\":true}"))
   .andExpect(status().isOk()).andExpect(jsonPath("$.nome").value("Estufa antiga")).andExpect(jsonPath("$.visivel").value(true));
 }
}
