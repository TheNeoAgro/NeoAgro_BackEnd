package com.neo.neoagro.repositories;
import com.neo.neoagro.models.SensorLeituraMeteo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.*;
public interface SensorLeituraMeteoRepository extends JpaRepository<SensorLeituraMeteo,Long> {
 List<SensorLeituraMeteo> findBySensorIdAndRecebidoEmBetweenOrderByRecebidoEmAsc(Integer sensorId,Instant inicio,Instant fim);
 Optional<SensorLeituraMeteo> findFirstBySensorIdOrderByRecebidoEmDescIdDesc(Integer sensorId);
}
