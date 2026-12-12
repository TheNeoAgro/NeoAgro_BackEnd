package com.neo.neoagro.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "tb_agrotoxico")
@Getter
@Setter
public class Agrotoxico {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "registro_agrotoxicos", unique = true)
    private String registroAgrotoxicos;

    @Column(name = "nome_comercial", nullable = false)
    private String nomeComercial;

    @Column(name = "nome_tecnico")
    private String nomeTecnico;

    @Column(name = "numero_registro", unique = true)
    private String numeroRegistro;

    private LocalDate validade;

    @Column(name = "praga_alvo")
    private String pragaAlvo;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Usuario usuario;

    @CreationTimestamp
    @Column(name = "criado_em", updatable = false)
    private LocalDateTime criadoEm;

    @UpdateTimestamp
    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;
}
