package com.neo.neoagro.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "tb_plantacao")
@Getter
@Setter
public class Plantacao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // terreno_id integer REFERENCES tb_terreno(id) NOT NULL
    @ManyToOne
    @JoinColumn(name = "terreno_id", nullable = false)
    private Terreno terreno;

    // semente_id integer REFERENCES tb_semente(id) NOT NULL
    @ManyToOne
    @JoinColumn(name = "semente_id", nullable = false)
    private Semente semente;

    @Column(name = "tipo_cultivo", nullable = false)
    private String tipoCultivo;

    @Column(name = "area_plantada")
    private Double areaPlantada;

    @Column(name = "data_plantio")
    private LocalDate dataPlantio;

    @Column(name = "metodo_cultivo")
    private String metodoCultivo;

    @Column(name = "insumo_utilizado")
    private String insumoUtilizado;

    @Column(name = "rendimento_esperado")
    private Double rendimentoEsperado;

    @CreationTimestamp
    @Column(name = "criado_em", updatable = false)
    private LocalDateTime criadoEm;

    @UpdateTimestamp
    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;
}
