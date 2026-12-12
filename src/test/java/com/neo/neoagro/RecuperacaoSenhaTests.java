package com.neo.neoagro;
import com.neo.neoagro.models.Usuario;
import com.neo.neoagro.repositories.*;
import com.neo.neoagro.services.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.Instant;
import java.util.UUID;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;
@SpringBootTest @ActiveProfiles("test")
class RecuperacaoSenhaTests {
 @Autowired RecuperacaoSenhaService service;
 @Autowired UsuarioRepository usuarios;
 @Autowired RecuperacaoSenhaRepository tokens;
 @Autowired PasswordEncoder encoder;
 @MockitoBean RecuperacaoEntregaService entrega;
 Usuario conta() { Usuario u=new Usuario(); u.setNome("Teste");u.setEmail(UUID.randomUUID()+"@example.test");u.setSenha(encoder.encode("Anterior123!"));return usuarios.save(u); }
 String solicitar(Usuario u) { var captor=org.mockito.ArgumentCaptor.forClass(String.class);service.solicitar(u.getEmail());verify(entrega,atLeastOnce()).enviar(eq(u.getEmail()),captor.capture());return captor.getValue(); }
 @Test void trocaSenhaUmaVez() {var u=conta();String t=solicitar(u);assertThat(tokens.findById(u.getId()).orElseThrow().getTokenHash()).isNotEqualTo(t);service.redefinir(t,"NovaSenha123!");assertThat(encoder.matches("NovaSenha123!",usuarios.findById(u.getId()).orElseThrow().getSenha())).isTrue();assertThatThrownBy(()->service.redefinir(t,"OutraSenha123!")).isInstanceOf(org.springframework.web.server.ResponseStatusException.class);}
 @Test void expiradoNaoAlteraSenha() {var u=conta();String t=solicitar(u);var p=tokens.findById(u.getId()).orElseThrow();p.setExpiraEm(Instant.now().minusSeconds(1));tokens.save(p);assertThatThrownBy(()->service.redefinir(t,"NovaSenha123!")).isInstanceOf(org.springframework.web.server.ResponseStatusException.class);assertThat(usuarios.findById(u.getId()).orElseThrow().getSenha()).isEqualTo(u.getSenha());}
 @Test void novoLinkInvalidaAnterior() {var u=conta();String antigo=solicitar(u);String novo=solicitar(u);assertThatThrownBy(()->service.redefinir(antigo,"NovaSenha123!")).isInstanceOf(org.springframework.web.server.ResponseStatusException.class);service.redefinir(novo,"NovaSenha123!");}
 @Test void inexistenteNaoEnvia() {service.solicitar(UUID.randomUUID()+"@example.test");verifyNoInteractions(entrega);}
 @Test void falhaEntregaPreservaLinkAnterior() {var u=conta();String t=solicitar(u);doThrow(new IllegalStateException()).when(entrega).enviar(eq(u.getEmail()),anyString());assertThatThrownBy(()->service.solicitar(u.getEmail())).isInstanceOf(IllegalStateException.class);service.redefinir(t,"NovaSenha123!");}
}
