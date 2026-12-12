package com.neo.neoagro.services;

import com.neo.neoagro.models.*;
import com.neo.neoagro.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.util.*;

@Service
public class CompartilhamentoService {
    public static final Set<String> MODULOS = Set.of("terrenos", "plantacoes", "colheitas", "sementes", "fertilizantes", "agrotoxicos", "aplicacoes-fertilizante", "aplicacoes-agrotoxico", "analises-solo");
    @Autowired private CompartilhamentoRepository repository;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private TerrenoRepository terrenos;
    @Autowired private AcessoService acesso;

    public record Entrada(String emailAgronomo, Set<String> modulos, Set<Integer> terrenos,
        boolean todosTerrenos, String permissao, LocalDate inicioRegistros, LocalDate fimRegistros, Instant expiraEm) {}
    public record Pessoa(Integer id, String nome, String email) {}
    public record Resumo(Integer id, Pessoa agricultor, Pessoa agronomo, Set<String> modulos,
        Set<Integer> terrenos, boolean todosTerrenos, String permissao, LocalDate inicioRegistros,
        LocalDate fimRegistros, Instant expiraEm, Instant criadoEm, String status) {}

    @Transactional(readOnly = true)
    public List<Resumo> enviados() {
        return repository.findAllByAgricultor_IdOrderByCriadoEmDesc(acesso.atual().getId()).stream().map(this::resumo).toList();
    }
    @Transactional(readOnly = true)
    public List<Resumo> recebidos() {
        if (!"AGRONOMO".equals(acesso.atual().getPerfil())) return List.of();
        return repository.findAllByAgronomo_IdOrderByCriadoEmDesc(acesso.atual().getId()).stream()
            .filter(this::ativo).map(this::resumo).toList();
    }
    @Transactional
    public Resumo criar(Entrada entrada) {
        var agricultor = acesso.atual();
        acesso.validar("AGRICULTOR".equals(agricultor.getPerfil()), "Somente o agricultor pode conceder acesso aos seus dados.");
        acesso.texto(entrada.emailAgronomo(), "o e-mail do agrônomo");
        var agronomo = usuarios.findByEmailIgnoreCase(entrada.emailAgronomo().trim())
            .filter(u -> "AGRONOMO".equals(u.getPerfil()))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Conta de agrônomo não encontrada. Confira o e-mail e a ativação da conta."));
        acesso.validar(entrada.modulos() != null && !entrada.modulos().isEmpty() && MODULOS.containsAll(entrada.modulos()), "Selecione os dados que deseja compartilhar.");
        acesso.validar(Set.of("CONSULTAR", "EDITAR").contains(Objects.toString(entrada.permissao(), "")), "Selecione a permissão.");
        acesso.validar(entrada.expiraEm() != null && entrada.expiraEm().isAfter(Instant.now()), "A validade do acesso deve ser futura.");
        acesso.validar(entrada.inicioRegistros() == null || entrada.fimRegistros() == null || !entrada.inicioRegistros().isAfter(entrada.fimRegistros()), "O início do período deve ser anterior ou igual ao fim.");
        Set<Integer> ids = entrada.terrenos() == null ? Set.of() : entrada.terrenos();
        acesso.validar(entrada.todosTerrenos() || !ids.isEmpty(), "Selecione pelo menos um terreno ou todos os terrenos.");
        var proprios = terrenos.findAllByUsuario_Id(agricultor.getId()).stream().map(Terreno::getId).toList();
        acesso.validar(proprios.containsAll(ids), "Selecione apenas seus próprios terrenos.");
        var c = new Compartilhamento();
        c.setAgricultor(agricultor); c.setAgronomo(agronomo);
        c.setModulos(new HashSet<>(entrada.modulos())); c.setTerrenos(new HashSet<>(entrada.todosTerrenos() ? Set.of() : ids));
        c.setTodosTerrenos(entrada.todosTerrenos()); c.setPermissao(entrada.permissao());
        c.setInicioRegistros(entrada.inicioRegistros()); c.setFimRegistros(entrada.fimRegistros());
        c.setExpiraEm(entrada.expiraEm()); c.setCriadoEm(Instant.now());
        return resumo(repository.save(c));
    }
    @Transactional
    public void revogar(Integer id) {
        var c = repository.findBloqueadoById(id).filter(v -> acesso.pertence(v.getAgricultor()))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compartilhamento não encontrado."));
        if (c.getRevogadoEm() == null) c.setRevogadoEm(Instant.now());
    }
    Compartilhamento recebido(Integer id, boolean editar) {
        var c = (editar ? repository.findBloqueadoById(id) : repository.findById(id))
            .filter(v -> v.getAgronomo().getId().equals(acesso.atual().getId()))
            .filter(v -> "AGRONOMO".equals(acesso.atual().getPerfil()))
            .filter(this::ativo)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compartilhamento indisponível, expirado ou revogado."));
        if (editar && !"EDITAR".equals(c.getPermissao())) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Este acesso permite somente consulta.");
        return c;
    }
    private boolean ativo(Compartilhamento c) { return c.getRevogadoEm() == null && c.getExpiraEm().isAfter(Instant.now()); }
    private Resumo resumo(Compartilhamento c) {
        return new Resumo(c.getId(), pessoa(c.getAgricultor()), pessoa(c.getAgronomo()), Set.copyOf(c.getModulos()),
            Set.copyOf(c.getTerrenos()), c.isTodosTerrenos(), c.getPermissao(), c.getInicioRegistros(), c.getFimRegistros(),
            c.getExpiraEm(), c.getCriadoEm(), c.getRevogadoEm() != null ? "REVOGADO" : ativo(c) ? "ATIVO" : "EXPIRADO");
    }
    private Pessoa pessoa(Usuario u) { return new Pessoa(u.getId(), u.getNome(), u.getEmail()); }
}
