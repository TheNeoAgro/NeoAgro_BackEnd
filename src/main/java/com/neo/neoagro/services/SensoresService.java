package com.neo.neoagro.services;
import com.neo.neoagro.models.*;
import com.neo.neoagro.repositories.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.*;
import java.util.*;
import java.util.stream.*;

@Service
public class SensoresService {
 private final SensorDispositivoRepository sensores; private final SensorLeituraRepository leituras; private final SensorLeituraMeteoRepository meteo; private final AcessoService acesso;
 private final SecureRandom random=new SecureRandom();
 public SensoresService(SensorDispositivoRepository sensores,SensorLeituraRepository leituras,SensorLeituraMeteoRepository meteo,AcessoService acesso){this.sensores=sensores;this.leituras=leituras;this.meteo=meteo;this.acesso=acesso;}
 public record SensorInfo(Integer id,String nome,String endpoint,String tipo) {}
 public record SensorCriado(Integer id,String nome,String endpoint,String chave,String tipo) {}
 public record Entrada(Double temperatura,Double umidade,Double chuva_intervalo_mm,Double chuva_total_mm,Double velocidade_vento_ms) { public Entrada(Double temperatura,Double umidade){this(temperatura,umidade,null,null,null);} }
 public record Registro(Long id,Double temperatura,Double umidade,Instant recebido_em) {}
 public record Faixa(Double minima,Double media,Double maxima) {}
 public record Resumo(long total,Faixa temperatura,Faixa umidade) {}
 public record Ponto(Double temperatura,Double umidade,Instant recebido_em,int amostras) {}
 public record Painel(String estacao,Instant gerado_em,Instant inicio,int horas,Registro ultima,Resumo resumo,List<Registro> registros,List<Ponto> pontos,int pagina,int paginas) {}
 public record RegistroMeteo(Long id,Double chuva_intervalo_mm,Double chuva_total_mm,Double velocidade_vento_ms,Instant recebido_em) {}
 public record PontoMeteo(Double chuva_intervalo_mm,Double chuva_total_mm,Double velocidade_vento_ms,Instant recebido_em,int amostras) {}
 public record ResumoMeteo(long total,Faixa chuva_intervalo_mm,Faixa chuva_total_mm,Faixa velocidade_vento_ms) {}
 public record PainelMeteo(String estacao,String tipo,Instant gerado_em,Instant inicio,int horas,RegistroMeteo ultima,ResumoMeteo resumo,List<RegistroMeteo> registros,List<PontoMeteo> pontos,int pagina,int paginas) {}
 public List<SensorInfo> listar(){return sensores.findByUsuarioIdOrderByIdAsc(acesso.atual().getId()).stream().filter(s->!Boolean.FALSE.equals(s.getAtivo())).map(this::info).toList();}
 @Transactional public SensorCriado criar(String nome){return criar(nome,"AMBIENTE");}
 @Transactional public SensorCriado criar(String nome,String tipo){String n=nome(nome);String t=tipo(tipo); byte[] bytes=new byte[32];random.nextBytes(bytes);String chave=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);SensorDispositivo s=new SensorDispositivo();s.setUsuarioId(acesso.atual().getId());s.setNome(n);s.setTipo(t);s.setChaveHash(hash(chave));s=sensores.save(s);return new SensorCriado(s.getId(),s.getNome(),endpoint(s),chave,t);}
 @Transactional public SensorInfo renomear(Integer id,String nome){SensorDispositivo s=proprio(id);s.setNome(nome(nome));return info(sensores.save(s));}
 @Transactional public SensorCriado renovarChave(Integer id){SensorDispositivo s=proprio(id);byte[] bytes=new byte[32];random.nextBytes(bytes);String chave=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);s.setChaveHash(hash(chave));sensores.save(s);return new SensorCriado(s.getId(),s.getNome(),endpoint(s),chave,tipo(s.getTipo()));}
 @Transactional public void excluir(Integer id){SensorDispositivo s=proprio(id);s.setAtivo(false);sensores.save(s);}
 public List<SensorInfo> arquivados(){return sensores.findByUsuarioIdOrderByIdAsc(acesso.atual().getId()).stream().filter(s->Boolean.FALSE.equals(s.getAtivo())).map(this::info).toList();}
 @Transactional public SensorInfo restaurar(Integer id){SensorDispositivo s=sensores.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Sensor não encontrado."));if(!s.getUsuarioId().equals(acesso.atual().getId()))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Sensor não encontrado.");s.setAtivo(true);return info(sensores.save(s));}
 @Transactional public void receber(Integer id,String chave,Entrada entrada){
  if(chave==null || chave.length()!=43)throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Chave do sensor inválida.");
  SensorDispositivo s=sensores.findByChaveHash(hash(chave)).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Chave do sensor inválida."));
  if(!s.getId().equals(id)||Boolean.FALSE.equals(s.getAtivo()))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Chave do sensor inválida.");
  if(entrada==null)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Leitura inválida.");
  String t=tipo(s.getTipo());
  if(t.equals("AMBIENTE")){
   if(!finito(entrada.temperatura(),-50,100)||!finito(entrada.umidade(),0,100))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Informe temperatura e umidade válidas.");
   SensorLeitura l=new SensorLeitura();l.setSensorId(id);l.setTemperatura(entrada.temperatura());l.setUmidade(entrada.umidade());l.setRecebidoEm(Instant.now());leituras.save(l);return;
  }
  SensorLeituraMeteo l=new SensorLeituraMeteo();l.setSensorId(id);l.setRecebidoEm(Instant.now());
  if(t.equals("PLUVIOMETRO")){
   if(!finito(entrada.chuva_intervalo_mm(),0,10000)||!finito(entrada.chuva_total_mm(),0,1000000))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Informe chuva_intervalo_mm e chuva_total_mm válidos.");
   l.setChuvaIntervaloMm(entrada.chuva_intervalo_mm());l.setChuvaTotalMm(entrada.chuva_total_mm());
  }else{
   if(!finito(entrada.velocidade_vento_ms(),0,150))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Informe velocidade_vento_ms válida.");
   l.setVelocidadeVentoMs(entrada.velocidade_vento_ms());
  }
  meteo.save(l);
 }
 private boolean finito(Double v,double min,double max){return v!=null&&Double.isFinite(v)&&v>=min&&v<=max;}
 public Painel painel(Integer id,int horas,int pagina){
  SensorDispositivo s=proprio(id);validar(horas,pagina);Instant fim=Instant.now(),inicio=fim.minus(Duration.ofHours(horas));
  List<Registro> todas=leituras.findBySensorIdAndRecebidoEmBetweenOrderByRecebidoEmAsc(id,inicio,fim).stream().map(this::registro).toList();
  Registro ultima=leituras.findFirstBySensorIdOrderByRecebidoEmDescIdDesc(id).map(this::registro).orElse(null);
  int total=todas.size(),paginas=Math.max(1,(total+7)/8),from=Math.max(0,total-(pagina+1)*8),to=Math.max(0,total-pagina*8);
  List<Registro> paginaDados=pagina>=paginas?List.of():new ArrayList<>(todas.subList(from,to));Collections.reverse(paginaDados);
  Map<Long,List<Registro>> grupos=todas.stream().collect(Collectors.groupingBy(r->r.recebido_em().toEpochMilli()/bucketMs(horas),LinkedHashMap::new,Collectors.toList()));
  List<Ponto> pontos=new ArrayList<>();for(List<Registro> parte:grupos.values())pontos.add(new Ponto(parte.stream().mapToDouble(Registro::temperatura).average().orElse(0),parte.stream().mapToDouble(Registro::umidade).average().orElse(0),parte.get(parte.size()-1).recebido_em(),parte.size()));
  return new Painel(s.getNome(),fim,inicio,horas,ultima,new Resumo(total,faixa(todas,true),faixa(todas,false)),paginaDados,pontos,pagina,paginas);
 }
 public Object painelQualquer(Integer id,int horas,int pagina){SensorDispositivo s=proprio(id);return tipo(s.getTipo()).equals("AMBIENTE")?painel(id,horas,pagina):painelMeteo(s,horas,pagina);}
 private PainelMeteo painelMeteo(SensorDispositivo s,int horas,int pagina){
  validar(horas,pagina);Instant fim=Instant.now(),inicio=fim.minus(Duration.ofHours(horas));
  List<RegistroMeteo> todas=meteo.findBySensorIdAndRecebidoEmBetweenOrderByRecebidoEmAsc(s.getId(),inicio,fim).stream().map(this::registroMeteo).toList();
  RegistroMeteo ultima=meteo.findFirstBySensorIdOrderByRecebidoEmDescIdDesc(s.getId()).map(this::registroMeteo).orElse(null);
  int total=todas.size(),paginas=Math.max(1,(total+7)/8),from=Math.max(0,total-(pagina+1)*8),to=Math.max(0,total-pagina*8);
  List<RegistroMeteo> paginaDados=pagina>=paginas?List.of():new ArrayList<>(todas.subList(from,to));Collections.reverse(paginaDados);
  Map<Long,List<RegistroMeteo>> grupos=todas.stream().collect(Collectors.groupingBy(r->r.recebido_em().toEpochMilli()/bucketMs(horas),LinkedHashMap::new,Collectors.toList()));
  List<PontoMeteo> pontos=new ArrayList<>();for(List<RegistroMeteo> parte:grupos.values()){
   RegistroMeteo ultimo=parte.get(parte.size()-1);
   pontos.add(new PontoMeteo(parte.stream().mapToDouble(r->r.chuva_intervalo_mm()==null?0:r.chuva_intervalo_mm()).sum(),ultimo.chuva_total_mm(),parte.stream().mapToDouble(r->r.velocidade_vento_ms()==null?0:r.velocidade_vento_ms()).average().orElse(0),ultimo.recebido_em(),parte.size()));
  }
  return new PainelMeteo(s.getNome(),tipo(s.getTipo()),fim,inicio,horas,ultima,new ResumoMeteo(total,faixaMeteo(todas,"chuva_intervalo_mm"),faixaMeteo(todas,"chuva_total_mm"),faixaMeteo(todas,"velocidade_vento_ms")),paginaDados,pontos,pagina,paginas);
 }
 private RegistroMeteo registroMeteo(SensorLeituraMeteo l){return new RegistroMeteo(l.getId(),l.getChuvaIntervaloMm(),l.getChuvaTotalMm(),l.getVelocidadeVentoMs(),l.getRecebidoEm());}
 private Faixa faixaMeteo(List<RegistroMeteo> dados,String campo){DoubleSummaryStatistics s=dados.stream().map(r->switch(campo){case "chuva_intervalo_mm"->r.chuva_intervalo_mm();case "chuva_total_mm"->r.chuva_total_mm();default->r.velocidade_vento_ms();}).filter(Objects::nonNull).mapToDouble(Double::doubleValue).summaryStatistics();return s.getCount()==0?new Faixa(null,null,null):new Faixa(s.getMin(),s.getAverage(),s.getMax());}
 private long bucketMs(int horas){return switch(horas){case 1->60000L;case 6->180000L;case 24->900000L;default->7200000L;};}
 public String csv(Integer id,int horas){SensorDispositivo s=proprio(id);validar(horas,0);Instant fim=Instant.now();if(!tipo(s.getTipo()).equals("AMBIENTE")){StringBuilder out=new StringBuilder("id,recebido_em,chuva_intervalo_mm,chuva_total_mm,velocidade_vento_ms\n");for(SensorLeituraMeteo l:meteo.findBySensorIdAndRecebidoEmBetweenOrderByRecebidoEmAsc(id,fim.minus(Duration.ofHours(horas)),fim)){out.append(l.getId()).append(',').append(l.getRecebidoEm()).append(',').append(l.getChuvaIntervaloMm()==null?"":l.getChuvaIntervaloMm()).append(',').append(l.getChuvaTotalMm()==null?"":l.getChuvaTotalMm()).append(',').append(l.getVelocidadeVentoMs()==null?"":l.getVelocidadeVentoMs()).append('\n');}return out.toString();}StringBuilder out=new StringBuilder("id,recebido_em,temperatura,umidade\n");for(SensorLeitura l:leituras.findBySensorIdAndRecebidoEmBetweenOrderByRecebidoEmAsc(s.getId(),fim.minus(Duration.ofHours(horas)),fim)){out.append(l.getId()).append(',').append(l.getRecebidoEm()).append(',').append(l.getTemperatura()).append(',').append(l.getUmidade()).append('\n');}return out.toString();}
 private SensorDispositivo proprio(Integer id){SensorDispositivo s=sensores.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Sensor não encontrado."));if(!s.getUsuarioId().equals(acesso.atual().getId())||Boolean.FALSE.equals(s.getAtivo()))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Sensor não encontrado.");return s;}
 private SensorInfo info(SensorDispositivo s){return new SensorInfo(s.getId(),s.getNome(),endpoint(s),tipo(s.getTipo()));}
 private String tipo(String t){String v=t==null||t.isBlank()?"AMBIENTE":t.trim().toUpperCase(Locale.ROOT);if(!Set.of("AMBIENTE","PLUVIOMETRO","VENTO").contains(v))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Tipo de sensor inválido.");return v;}
 private String endpoint(SensorDispositivo s){return "/api/sensores/"+s.getId()+"/leituras";}
 private String nome(String n){if(n==null || n.isBlank() || n.trim().length()>80)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Informe um nome de até 80 caracteres.");return n.trim();}
 private void validar(int h,int p){if(!Set.of(1,6,24,168).contains(h)||p<0||p>1000000)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Período ou página inválida.");}
 private Registro registro(SensorLeitura l){return new Registro(l.getId(),l.getTemperatura(),l.getUmidade(),l.getRecebidoEm());}
 private Faixa faixa(List<Registro> dados,boolean temp){DoubleSummaryStatistics s=dados.stream().mapToDouble(r->temp?r.temperatura():r.umidade()).summaryStatistics();return dados.isEmpty()?new Faixa(null,null,null):new Faixa(s.getMin(),s.getAverage(),s.getMax());}
 private String hash(String v){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(v.getBytes(StandardCharsets.UTF_8)));}catch(NoSuchAlgorithmException e){throw new IllegalStateException(e);}}
}
