package com.neo.neoagro.services;
import com.neo.neoagro.models.SensorOriginalPreferencia;
import com.neo.neoagro.repositories.SensorOriginalPreferenciaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Service
public class SensorOriginalService {
 private final SensorOriginalPreferenciaRepository repositorio; private final AcessoService acesso;
 private final String dono, nomePadrao;
 public SensorOriginalService(SensorOriginalPreferenciaRepository repositorio,AcessoService acesso,
   @Value("${neoagro.iot.owner-email:${NEOAGRO_IOT_OWNER_EMAIL:}}") String dono,
   @Value("${neoagro.iot.station-name:${NEOAGRO_IOT_STATION_NAME:Estação 01}}") String nomePadrao){this.repositorio=repositorio;this.acesso=acesso;this.dono=dono;this.nomePadrao=nomePadrao;}
 public record Preferencia(String nome,boolean visivel) { }
 private Integer usuario(){var u=acesso.atual();if(dono.isBlank()||!dono.equalsIgnoreCase(u.getEmail()))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Estação original não encontrada.");return u.getId();}
 public Preferencia ler(){return repositorio.findById(usuario()).map(p->new Preferencia(p.getNome(),p.getVisivel())).orElse(new Preferencia(nomePadrao,true));}
 @Transactional public Preferencia atualizar(String nome,Boolean visivel){Integer id=usuario();SensorOriginalPreferencia p=repositorio.findById(id).orElseGet(()->{SensorOriginalPreferencia novo=new SensorOriginalPreferencia();novo.setUsuarioId(id);novo.setNome(nomePadrao);novo.setVisivel(true);return novo;});if(nome!=null){if(nome.isBlank()||nome.trim().length()>80)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Informe um nome de até 80 caracteres.");p.setNome(nome.trim());}if(visivel!=null)p.setVisivel(visivel);repositorio.save(p);return new Preferencia(p.getNome(),p.getVisivel());}
}
