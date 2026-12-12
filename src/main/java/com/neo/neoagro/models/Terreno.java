package com.neo.neoagro.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tb_terreno")
@Getter
@Setter
public class Terreno {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // usuario_id integer REFERENCES tb_usuario(id) NOT NULL
    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Usuario usuario;

    private String apelido;
    private String municipio;
    private String uf;
    private Double areaTotal;

    @Column(name = "registro_cartorio")
    private String registroCartorio;

    @Column(name = "certidao_negativa")
    private String certidaoNegativa;

    @Column(name = "lei_protecao_vegetacao")
    private String leiProtecaoVegetacao;

    private String zoneamento;

    @Column(name = "regularidade_fiscal")
    private String regularidadeFiscal;

    @Column(name = "conformidade_legislacao")
    private String conformidadeLegislacao;

    @Column(precision = 10, scale = 6)
    private BigDecimal latitude;

    @Column(precision = 10, scale = 6)
    private BigDecimal  longitude;

    @CreationTimestamp
    @Column(name = "criado_em", updatable = false)
    private LocalDateTime criadoEm;

    @UpdateTimestamp
    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;
}
