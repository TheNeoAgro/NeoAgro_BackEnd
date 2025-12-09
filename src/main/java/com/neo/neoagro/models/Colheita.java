package com.neo.neoagro.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "tb_colheita")
@Getter
@Setter
public class Colheita {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // plantacao_id integer REFERENCES tb_plantacao(id) NOT NULL
    @ManyToOne
    @JoinColumn(name = "plantacao_id", nullable = false)
    private Plantacao plantacao;

    // terreno_id integer REFERENCES tb_terreno(id) NOT NULL
    @ManyToOne
    @JoinColumn(name = "terreno_id", nullable = false)
    private Terreno terreno;

    @Column(name = "data_colheita", nullable = false)
    private LocalDate dataColheita;

    @Column(name = "quantidade_total_colhida")
    private Double quantidadeTotalColhida;

    @Column(name = "umidade_grao")
    private Double umidadeGrao;

    @CreationTimestamp
    @Column(name = "criado_em", updatable = false)
    private LocalDateTime criadoEm;

    @UpdateTimestamp
    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;
}
