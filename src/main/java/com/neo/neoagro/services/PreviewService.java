package com.neo.neoagro.services;
import com.neo.neoagro.models.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Dados fictícios opcionais, exclusivamente no banco separado do perfil preview. */
@Service @Profile("preview")
public class PreviewService {
    @Autowired private AcessoService acesso;
    @Autowired private TerrenoService terrenos;
    @Autowired private SementeService sementes;
    @Autowired private PlantacaoService plantacoes;
    @Autowired private FertilizanteService fertilizantes;
    @Autowired private AplicacaoFertilizanteService aplicacoes;
    @Autowired private ColheitaService colheitas;
    @Transactional
    public void exemplo() {
        acesso.validar(terrenos.findAll().isEmpty(), "Os exemplos só podem ser adicionados a uma conta sem terrenos.");
        var norte = terreno("Talhão Norte · exemplo", 125000, "-24.954", "-53.455");
        var sul = terreno("Talhão Sul · exemplo", 80000, "-24.968", "-53.460");
        var soja = semente("Soja · exemplo", "Variedade demonstrativa");
        var milho = semente("Milho · exemplo", "Variedade demonstrativa");
        var cultivoSoja = cultivo(norte, soja, "Soja", 100000, LocalDate.now().minusDays(140));
        cultivo(sul, milho, "Milho", 75000, LocalDate.now().minusDays(20));
        var produto = new Fertilizante(); produto.setNome("Fertilizante · exemplo"); produto.setComposicao("Registro demonstrativo");
        produto = fertilizantes.create(produto);
        var aplicacao = new AplicacaoFertilizante(); aplicacao.setPlantacao(cultivoSoja); aplicacao.setFertilizante(produto);
        aplicacao.setAreaAplicacao(100000.0); aplicacao.setQuantidadeUtilizada(100.0); aplicacao.setUnidade("kg");
        aplicacao.setFinalidade("NUTRICAO"); aplicacao.setMotivoAplicacao("Dados fictícios para avaliação da interface; não representam recomendação de uso.");
        aplicacao.setDataHoraAplicacao(LocalDate.now().minusDays(100).atTime(8, 30)); aplicacoes.create(aplicacao);
        var colheita = new Colheita(); colheita.setPlantacao(cultivoSoja); colheita.setDataColheita(LocalDate.now().minusDays(7));
        colheita.setQuantidadeTotalColhida(32000.0); colheita.setUmidadeGrao(13.0); colheitas.create(colheita);
    }
    private Terreno terreno(String nome, double area, String latitude, String longitude) {
        var t = new Terreno(); t.setApelido(nome); t.setAreaTotal(area); t.setMunicipio("Cascavel"); t.setUf("PR");
        t.setLatitude(new BigDecimal(latitude)); t.setLongitude(new BigDecimal(longitude)); return terrenos.create(t);
    }
    private Semente semente(String nome, String variedade) {
        var s = new Semente(); s.setNome(nome); s.setVariedades(variedade); return sementes.create(s);
    }
    private Plantacao cultivo(Terreno terreno, Semente semente, String tipo, double area, LocalDate data) {
        var p = new Plantacao(); p.setTerreno(terreno); p.setSemente(semente); p.setTipoCultivo(tipo); p.setAreaPlantada(area); p.setDataPlantio(data); p.setMetodoCultivo("Plantio direto"); return plantacoes.create(p);
    }
}
