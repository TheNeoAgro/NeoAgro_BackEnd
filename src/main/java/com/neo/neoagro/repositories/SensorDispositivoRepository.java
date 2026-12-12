package com.neo.neoagro.repositories;
import com.neo.neoagro.models.SensorDispositivo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface SensorDispositivoRepository extends JpaRepository<SensorDispositivo,Integer> {
 List<SensorDispositivo> findByUsuarioIdOrderByIdAsc(Integer usuarioId);
 Optional<SensorDispositivo> findByChaveHash(String chaveHash);
}
