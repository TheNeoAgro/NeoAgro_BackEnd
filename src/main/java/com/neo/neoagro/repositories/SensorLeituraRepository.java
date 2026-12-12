package com.neo.neoagro.repositories;
import com.neo.neoagro.models.SensorLeitura;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.*;
public interface SensorLeituraRepository extends JpaRepository<SensorLeitura,Long> {
 List<SensorLeitura> findBySensorIdAndRecebidoEmBetweenOrderByRecebidoEmAsc(Integer sensorId,Instant inicio,Instant fim);
 Optional<SensorLeitura> findFirstBySensorIdOrderByRecebidoEmDescIdDesc(Integer sensorId);
}
