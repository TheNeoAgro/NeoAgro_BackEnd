package com.neo.neoagro.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "tb_aplicacao_fertilizante")
@Getter
@Setter
public class AplicacaoFertilizante {
    @ManyToOne
    @JoinColumn(name = "plantacao_id")
    private Plantacao plantacao;

    private Double quantidadeUtilizada;
    private String unidade;
    private String finalidade;
    private String ocorrencia;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // terreno_id integer REFERENCES tb_terreno(id) NOT NULL
    @ManyToOne
    @JoinColumn(name = "terreno_id", nullable = false)
    private Terreno terreno;

    // fertilizante_id integer REFERENCES tb_fertilizante(id) NOT NULL
    @ManyToOne
    @JoinColumn(name = "fertilizante_id", nullable = false)
    private Fertilizante fertilizante;

    // tecnico_id integer REFERENCES tb_usuario(id)
    @ManyToOne
    @JoinColumn(name = "tecnico_id")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Usuario tecnico;

    @Column(name = "area_aplicacao")
    private Double areaAplicacao;

    @Column(name = "motivo_aplicacao")
    private String motivoAplicacao;

    @Column(name = "condicoes_ambientais")
    private String condicoesAmbientais;

    @Column(name = "data_hora_aplicacao")
    private LocalDateTime dataHoraAplicacao;

    @CreationTimestamp
    @Column(name = "criado_em", updatable = false)
    private LocalDateTime criadoEm;

    @UpdateTimestamp
    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

}
