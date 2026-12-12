package com.neo.neoagro.models;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="tb_sensor_dispositivo") @Getter @Setter @NoArgsConstructor
public class SensorDispositivo {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer id;
 @Column(nullable=false) private Integer usuarioId;
 @Column(nullable=false,length=80) private String nome;
 @Column(nullable=false,unique=true,length=64) private String chaveHash;
 @Column(nullable=false) private Boolean ativo=true;
 @Column(length=24) private String tipo="AMBIENTE";
}
