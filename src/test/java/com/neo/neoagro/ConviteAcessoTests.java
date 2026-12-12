package com.neo.neoagro;

import com.fasterxml.jackson.databind.*;
import com.neo.neoagro.models.Usuario;
import com.neo.neoagro.repositories.*;
import com.neo.neoagro.services.ConviteAcessoService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.*;
import java.time.Instant;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "neoagro.acesso.admin-emails=admin@example.test,bootstrap@example.test")
@AutoConfigureMockMvc @ActiveProfiles("test")
class ConviteAcessoTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UsuarioRepository usuarios;
    @Autowired ConviteAcessoRepository convites;
    @Autowired ConviteAcessoService service;
    @Autowired PasswordEncoder encoder;
    MockHttpSession admin;

    @BeforeEach void prepararAdmin() throws Exception {
        if (!usuarios.existsByEmailIgnoreCase("admin@example.test")) {
            Usuario usuario = new Usuario();
            usuario.setNome("Admin Teste"); usuario.setEmail("admin@example.test");
            usuario.setSenha(encoder.encode("SenhaTeste123!")); usuario.setTermosAceitos(true);
            usuarios.save(usuario);
        }
        admin = login("ADMIN@example.test");
    }
    MockHttpSession login(String email) throws Exception {
        return (MockHttpSession) mvc.perform(post("/api/auth/login").with(csrf()).contentType("application/json")
            .content(json.writeValueAsString(Map.of("email", email, "senha", "SenhaTeste123!"))))
            .andExpect(status().isOk()).andReturn().getRequest().getSession();
    }
    JsonNode gerar(String email) throws Exception {
        return json.readTree(mvc.perform(post("/api/convites").session(admin).with(csrf()).contentType("application/json")
            .content(json.writeValueAsString(Map.of("email", email, "perfil", "AGRONOMO", "dias", 7))))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.convite.codigoHash").doesNotExist())
            .andReturn().getResponse().getContentAsString());
    }
    Map<String, Object> cadastro(String email, String codigo) {
        return new HashMap<>(Map.of("nome", "Conta Convidada", "email", email, "senha", "SenhaTeste123!",
            "termosAceitos", true, "codigoAcesso", codigo, "perfil", "ADMIN", "roles", List.of(Map.of("id", 1))));
    }
    ResultActions registrar(Map<String, Object> body) throws Exception {
        return mvc.perform(post("/api/auth/register").with(csrf()).contentType("application/json").content(json.writeValueAsString(body)));
    }
    String email() { return UUID.randomUUID() + "@example.test"; }

    @Test void codigoAtivaUmaVezEPerfilVemDoConvite() throws Exception {
        String email = email(); var emitido = gerar(email); String codigo = emitido.get("codigo").asText();
        assertThat(codigo).hasSize(43);
        assertThat(convites.findById(emitido.at("/convite/id").asInt()).orElseThrow().getCodigoHash())
            .isEqualTo(ConviteAcessoService.hash(codigo)).isNotEqualTo(codigo);
        mvc.perform(get("/api/convites").session(admin)).andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString(codigo))))
            .andExpect(jsonPath("$[*].codigoHash").isEmpty());
        registrar(cadastro(email, codigo)).andExpect(status().isCreated()).andExpect(jsonPath("$.perfil").value("AGRONOMO"))
            .andExpect(jsonPath("$.senha").doesNotExist()).andExpect(jsonPath("$.roles").isEmpty());
        registrar(cadastro(email(), codigo)).andExpect(status().isBadRequest());
        var convidado = login(email);
        mvc.perform(get("/api/convites/permissao").session(convidado)).andExpect(jsonPath("$.gerenciar").value(false));
        mvc.perform(get("/api/convites").session(convidado)).andExpect(status().isForbidden());
        mvc.perform(post("/api/convites").session(convidado).with(csrf()).contentType("application/json")
            .content(json.writeValueAsString(Map.of("email", email(), "perfil", "AGRICULTOR", "dias", 7))))
            .andExpect(status().isForbidden());
        mvc.perform(delete("/api/convites/" + emitido.at("/convite/id").asInt()).session(convidado).with(csrf())).andExpect(status().isForbidden());
    }
    @Test void cadastroSemCodigoEOuEmailDiferenteNaoAtivam() throws Exception {
        String email = email(); var emitido = gerar(email); String codigo = emitido.get("codigo").asText();
        var semCodigo = cadastro(email, codigo); semCodigo.remove("codigoAcesso");
        registrar(semCodigo).andExpect(status().isBadRequest());
        registrar(cadastro(email(), codigo)).andExpect(status().isBadRequest());
        registrar(cadastro(email, "invalido")).andExpect(status().isBadRequest());
        registrar(cadastro(email.toUpperCase(Locale.ROOT), codigo)).andExpect(status().isCreated());
    }
    @Test void revogadoEExpiradoNaoAtivam() throws Exception {
        String email = email(); var emitido = gerar(email); int id = emitido.at("/convite/id").asInt();
        mvc.perform(delete("/api/convites/" + id).session(admin).with(csrf())).andExpect(status().isNoContent());
        registrar(cadastro(email, emitido.get("codigo").asText())).andExpect(status().isBadRequest());
        mvc.perform(delete("/api/convites/" + id).session(admin).with(csrf())).andExpect(status().isConflict());
        emitido = gerar(email); var expirado = convites.findById(emitido.at("/convite/id").asInt()).orElseThrow();
        expirado.setExpiraEm(Instant.now().minusSeconds(1)); convites.save(expirado);
        registrar(cadastro(email, emitido.get("codigo").asText())).andExpect(status().isBadRequest());
        assertThat(usuarios.existsByEmailIgnoreCase(email)).isFalse();
    }
    @Test void falhaNoCadastroPreservaCodigo() throws Exception {
        String email = email(); var emitido = gerar(email); String codigo = emitido.get("codigo").asText();
        var invalido = cadastro(email, codigo); invalido.put("senha", "curta");
        registrar(invalido).andExpect(status().isBadRequest());
        registrar(cadastro(email, codigo)).andExpect(status().isCreated());
    }
    @Test void gerarExigeAdminECsrfEValidadeCorreta() throws Exception {
        mvc.perform(get("/api/convites")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/convites/permissao").session(admin)).andExpect(jsonPath("$.gerenciar").value(true));
        mvc.perform(post("/api/convites").session(admin).contentType("application/json").content("{}"))
            .andExpect(status().isForbidden());
        for (int dias : List.of(0, 31)) mvc.perform(post("/api/convites").session(admin).with(csrf()).contentType("application/json")
            .content(json.writeValueAsString(Map.of("email", email(), "perfil", "AGRONOMO", "dias", dias))))
            .andExpect(status().isBadRequest());
    }
    @Test void bootstrapNaoAbreCadastroNemAceitaEmailNaoAutorizado() {
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> service.inicializar("intruso@example.test", "a".repeat(43)))
            .isInstanceOf(IllegalStateException.class);
        long antes = convites.count();
        service.inicializar("admin@example.test", "a".repeat(43));
        assertThat(convites.count()).isEqualTo(antes); // Conta já existente não recebe novo código.
    }
    @Test void codigoInicialSoEEmitidoUmaVez() throws Exception {
        String codigo = "b".repeat(43);
        service.inicializar("bootstrap@example.test", codigo);
        long antes = convites.count();
        service.inicializar("bootstrap@example.test", "c".repeat(43));
        assertThat(convites.count()).isEqualTo(antes);
        registrar(cadastro("bootstrap@example.test", codigo)).andExpect(status().isCreated());
        mvc.perform(get("/api/convites/permissao").session(login("bootstrap@example.test")))
            .andExpect(jsonPath("$.gerenciar").value(true));
    }
}
