package com.neo.neoagro.models;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="tb_sensor_original_preferencia") @Getter @Setter @NoArgsConstructor
public class SensorOriginalPreferencia {
 @Id private Integer usuarioId;
 @Column(nullable=false,length=80) private String nome;
 @Column(nullable=false) private Boolean visivel;
}
