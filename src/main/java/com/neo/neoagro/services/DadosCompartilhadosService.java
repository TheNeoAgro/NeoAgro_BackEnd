package com.neo.neoagro.services;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.neo.neoagro.models.*;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.util.*;

@Service
public class DadosCompartilhadosService {
    @Autowired private CompartilhamentoService compartilhamentos;
    @Autowired private ObjectMapper json;
    @Autowired private TerrenoService terrenos;
    @Autowired private SementeService sementes;
    @Autowired private FertilizanteService fertilizantes;
    @Autowired private AgrotoxicoService agrotoxicos;
    @Autowired private PlantacaoService plantacoes;
    @Autowired private ColheitaService colheitas;
    @Autowired private AplicacaoFertilizanteService fertilizacoes;
    @Autowired private AplicacaoAgrotoxicoService defensivos;
    @Autowired private AnaliseSoloService analises;
    private static final Map<String, List<String>> CAMPOS = Map.ofEntries(
        Map.entry("terrenos", List.of("apelido", "municipio", "uf", "areaTotal", "latitude", "longitude", "registroCartorio", "certidaoNegativa")),
        Map.entry("sementes", List.of("nome", "variedades", "numeroRenasem", "validade")),
        Map.entry("fertilizantes", List.of("nome", "composicao", "numeroRegistro", "dosagemRecomendada", "validade")),
        Map.entry("agrotoxicos", List.of("nomeComercial", "numeroRegistro", "pragaAlvo", "nomeTecnico", "validade")),
        Map.entry("plantacoes", List.of("tipoCultivo", "areaPlantada", "dataPlantio", "metodoCultivo", "insumoUtilizado", "rendimentoEsperado", "terreno", "semente")),
        Map.entry("colheitas", List.of("dataColheita", "quantidadeTotalColhida", "umidadeGrao", "terreno", "plantacao")),
        Map.entry("aplicacoes-fertilizante", List.of("areaAplicacao", "quantidadeUtilizada", "unidade", "dataHoraAplicacao", "finalidade", "ocorrencia", "motivoAplicacao", "condicoesAmbientais", "terreno", "plantacao", "fertilizante")),
        Map.entry("aplicacoes-agrotoxico", List.of("areaAplicacao", "quantidadeUtilizada", "unidade", "dataHoraAplicacao", "finalidade", "ocorrencia", "motivoAplicacao", "condicoesAmbientais", "terreno", "plantacao", "agrotoxico")),
        Map.entry("analises-solo", List.of("dataAnalise", "ph", "nutrientes", "textura", "umidade", "contaminantes", "terreno"))
    );
    private static final Set<String> RELACOES = Set.of("terreno", "plantacao", "semente", "fertilizante", "agrotoxico");

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listar(Integer id, String modulo) {
        var c = autorizado(id, modulo, false);
        return registros(modulo, c.getAgricultor()).stream().filter(v -> noEscopo(c, v))
            .map(v -> resposta(modulo, v)).toList();
    }
    @Transactional
    public Map<String, Object> salvar(Integer id, String modulo, Integer registroId, JsonNode entrada) throws com.fasterxml.jackson.core.JsonProcessingException {
        var c = autorizado(id, modulo, true);
        if (!entrada.isObject()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe os campos do registro.");
        if (registroId != null) {
            var anterior = registros(modulo, c.getAgricultor()).stream().filter(v -> Objects.equals(campo(v, "id"), registroId))
                .filter(v -> noEscopo(c, v)).findFirst().orElseThrow(this::naoEncontrado);
        }
        // Somente os campos do formulário entram no modelo; titularidade e autoria são definidas no serviço.
        ObjectNode campos = json.createObjectNode();
        for (String campo : CAMPOS.get(modulo)) {
            if (entrada.has(campo)) {
                if (RELACOES.contains(campo)) {
                    ObjectNode vinculo = json.createObjectNode();
                    vinculo.set("id", entrada.path(campo).path("id"));
                    campos.set(campo, vinculo);
                } else campos.set(campo, entrada.get(campo));
            }
        }
        Object model = switch (modulo) {
            case "terrenos" -> json.treeToValue(campos, Terreno.class);
            case "sementes" -> json.treeToValue(campos, Semente.class);
            case "fertilizantes" -> json.treeToValue(campos, Fertilizante.class);
            case "agrotoxicos" -> json.treeToValue(campos, Agrotoxico.class);
            case "plantacoes" -> json.treeToValue(campos, Plantacao.class);
            case "colheitas" -> json.treeToValue(campos, Colheita.class);
            case "aplicacoes-fertilizante" -> json.treeToValue(campos, AplicacaoFertilizante.class);
            case "aplicacoes-agrotoxico" -> json.treeToValue(campos, AplicacaoAgrotoxico.class);
            case "analises-solo" -> json.treeToValue(campos, AnaliseSolo.class);
            default -> throw naoEncontrado();
        };
        resolverTerreno(model, c.getAgricultor());
        if (model instanceof Terreno t) t.setId(registroId);
        if (!noEscopo(c, model)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "O terreno ou a data estão fora do compartilhamento.");
        Object salvo = switch (modulo) {
            case "terrenos" -> registroId == null ? terrenos.create((Terreno) model, c.getAgricultor()) : terrenos.update(registroId, (Terreno) model, c.getAgricultor()).orElseThrow(this::naoEncontrado);
            case "sementes" -> registroId == null ? sementes.create((Semente) model, c.getAgricultor()) : sementes.update(registroId, (Semente) model, c.getAgricultor()).orElseThrow(this::naoEncontrado);
            case "fertilizantes" -> registroId == null ? fertilizantes.create((Fertilizante) model, c.getAgricultor()) : fertilizantes.update(registroId, (Fertilizante) model, c.getAgricultor()).orElseThrow(this::naoEncontrado);
            case "agrotoxicos" -> registroId == null ? agrotoxicos.create((Agrotoxico) model, c.getAgricultor()) : agrotoxicos.update(registroId, (Agrotoxico) model, c.getAgricultor()).orElseThrow(this::naoEncontrado);
            case "plantacoes" -> registroId == null ? plantacoes.create((Plantacao) model, c.getAgricultor()) : plantacoes.update(registroId, (Plantacao) model, c.getAgricultor()).orElseThrow(this::naoEncontrado);
            case "colheitas" -> registroId == null ? colheitas.create((Colheita) model, c.getAgricultor()) : colheitas.update(registroId, (Colheita) model, c.getAgricultor()).orElseThrow(this::naoEncontrado);
            case "aplicacoes-fertilizante" -> registroId == null ? fertilizacoes.create((AplicacaoFertilizante) model, c.getAgricultor()) : fertilizacoes.update(registroId, (AplicacaoFertilizante) model, c.getAgricultor()).orElseThrow(this::naoEncontrado);
            case "aplicacoes-agrotoxico" -> registroId == null ? defensivos.create((AplicacaoAgrotoxico) model, c.getAgricultor()) : defensivos.update(registroId, (AplicacaoAgrotoxico) model, c.getAgricultor()).orElseThrow(this::naoEncontrado);
            case "analises-solo" -> registroId == null ? analises.create((AnaliseSolo) model, c.getAgricultor()) : analises.update(registroId, (AnaliseSolo) model, c.getAgricultor()).orElseThrow(this::naoEncontrado);
            default -> throw naoEncontrado();
        };
        return resposta(modulo, salvo);
    }
    @Transactional(readOnly = true)
    public List<Map<String, Object>> referencias(Integer id, String modulo, String origem) {
        var c = autorizado(id, modulo, true);
        Set<String> permitidas = switch (modulo) {
            case "plantacoes" -> Set.of("terrenos", "sementes");
            case "colheitas" -> Set.of("terrenos", "plantacoes");
            case "aplicacoes-fertilizante" -> Set.of("terrenos", "plantacoes", "fertilizantes");
            case "aplicacoes-agrotoxico" -> Set.of("terrenos", "plantacoes", "agrotoxicos");
            case "analises-solo" -> Set.of("terrenos");
            default -> Set.of();
        };
        if (!permitidas.contains(origem)) throw naoEncontrado();
        // Referências contêm apenas identificação; não expõem histórico, documentos ou coordenadas.
        return registros(origem, c.getAgricultor()).stream().filter(v -> {
            var terreno = terreno(v);
            return terreno == null || terrenoPermitido(c, terreno.getId());
        }).map(this::referencia).toList();
    }
    private Compartilhamento autorizado(Integer id, String modulo, boolean editar) {
        var c = compartilhamentos.recebido(id, editar);
        if (!c.getModulos().contains(modulo) || !CAMPOS.containsKey(modulo))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Este tipo de dado não foi compartilhado.");
        return c;
    }
    private List<?> registros(String modulo, Usuario titular) {
        return switch (modulo) {
            case "terrenos" -> terrenos.findAll(titular);
            case "sementes" -> sementes.findAll(titular);
            case "fertilizantes" -> fertilizantes.findAll(titular);
            case "agrotoxicos" -> agrotoxicos.findAll(titular);
            case "plantacoes" -> plantacoes.findAll(titular);
            case "colheitas" -> colheitas.findAll(titular);
            case "aplicacoes-fertilizante" -> fertilizacoes.findAll(titular);
            case "aplicacoes-agrotoxico" -> defensivos.findAll(titular);
            case "analises-solo" -> analises.findAll(titular);
            default -> throw naoEncontrado();
        };
    }
    private void resolverTerreno(Object model, Usuario titular) {
        if (model instanceof Plantacao p) p.setTerreno(terreno(p.getTerreno(), titular));
        if (model instanceof AnaliseSolo a) a.setTerreno(terreno(a.getTerreno(), titular));
        if (model instanceof Colheita c) { c.setPlantacao(cultivo(c.getPlantacao(), titular)); c.setTerreno(c.getPlantacao().getTerreno()); }
        if (model instanceof AplicacaoFertilizante a) { a.setPlantacao(cultivo(a.getPlantacao(), titular)); a.setTerreno(a.getPlantacao().getTerreno()); }
        if (model instanceof AplicacaoAgrotoxico a) { a.setPlantacao(cultivo(a.getPlantacao(), titular)); a.setTerreno(a.getPlantacao().getTerreno()); }
    }
    private Terreno terreno(Terreno t, Usuario titular) {
        if (t == null || t.getId() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecione o terreno.");
        return terrenos.findById(t.getId(), titular).orElseThrow(this::naoEncontrado);
    }
    private Plantacao cultivo(Plantacao p, Usuario titular) {
        if (p == null || p.getId() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecione o cultivo.");
        return plantacoes.findById(p.getId(), titular).orElseThrow(this::naoEncontrado);
    }
    private Terreno terreno(Object model) {
        return switch (model) {
            case Terreno t -> t;
            case Plantacao p -> p.getTerreno();
            case Colheita c -> c.getTerreno();
            case AplicacaoFertilizante a -> a.getTerreno();
            case AplicacaoAgrotoxico a -> a.getTerreno();
            case AnaliseSolo a -> a.getTerreno();
            default -> null;
        };
    }
    private boolean terrenoPermitido(Compartilhamento c, Integer id) {
        return c.isTodosTerrenos() || (id != null && c.getTerrenos().contains(id));
    }
    private boolean noEscopo(Compartilhamento c, Object model) {
        var terreno = terreno(model);
        if (terreno != null && !terrenoPermitido(c, terreno.getId())) return false;
        LocalDate data = switch (model) {
            case Plantacao p -> p.getDataPlantio();
            case Colheita h -> h.getDataColheita();
            case AplicacaoFertilizante a -> a.getDataHoraAplicacao() == null ? null : a.getDataHoraAplicacao().toLocalDate();
            case AplicacaoAgrotoxico a -> a.getDataHoraAplicacao() == null ? null : a.getDataHoraAplicacao().toLocalDate();
            case AnaliseSolo a -> a.getDataAnalise();
            default -> null;
        };
        // Terrenos e cadastros de produtos não são históricos datados.
        boolean historico = model instanceof Plantacao || model instanceof Colheita || model instanceof AplicacaoFertilizante || model instanceof AplicacaoAgrotoxico || model instanceof AnaliseSolo;
        if (!historico) return true;
        return data != null && (c.getInicioRegistros() == null || !data.isBefore(c.getInicioRegistros()))
            && (c.getFimRegistros() == null || !data.isAfter(c.getFimRegistros()));
    }
    private Map<String, Object> resposta(String modulo, Object model) {
        var resultado = new LinkedHashMap<String, Object>();
        resultado.put("id", campo(model, "id"));
        for (String field : CAMPOS.get(modulo)) {
            Object value = campo(model, field);
            resultado.put(field, RELACOES.contains(field) && value != null ? referencia(value) : value);
        }
        return resultado;
    }
    private Map<String, Object> referencia(Object model) {
        var r = new LinkedHashMap<String, Object>();
        r.put("id", campo(model, "id"));
        if (model instanceof Terreno t) r.put("apelido", t.getApelido());
        if (model instanceof Plantacao p) { r.put("tipoCultivo", p.getTipoCultivo()); r.put("terreno", referencia(p.getTerreno())); }
        if (model instanceof Semente s) { r.put("nome", s.getNome()); r.put("variedades", s.getVariedades()); }
        if (model instanceof Fertilizante f) r.put("nome", f.getNome());
        if (model instanceof Agrotoxico a) r.put("nomeComercial", a.getNomeComercial());
        return r;
    }
    private Object campo(Object model, String nome) { return new BeanWrapperImpl(model).getPropertyValue(nome); }
    private ResponseStatusException naoEncontrado() { return new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro não encontrado no compartilhamento."); }
}
