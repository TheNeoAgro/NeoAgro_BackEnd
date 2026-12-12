package com.neo.neoagro.models;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
@Entity @Table(name="tb_sensor_leitura",indexes=@Index(name="idx_sensor_leitura_sensor_data",columnList="sensorId,recebidoEm"))
@Getter @Setter @NoArgsConstructor
public class SensorLeitura {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private Integer sensorId;
 @Column(nullable=false) private Double temperatura;
 @Column(nullable=false) private Double umidade;
 @Column(nullable=false) private Instant recebidoEm;
}
