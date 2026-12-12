package com.neo.neoagro.models;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
@Entity @Table(name="tb_sensor_leitura_meteo",indexes=@Index(name="idx_sensor_meteo_data",columnList="sensorId,recebidoEm"))
@Getter @Setter @NoArgsConstructor
public class SensorLeituraMeteo {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private Integer sensorId;
 private Double chuvaIntervaloMm;
 private Double chuvaTotalMm;
 private Double velocidadeVentoMs;
 @Column(nullable=false) private Instant recebidoEm;
}
