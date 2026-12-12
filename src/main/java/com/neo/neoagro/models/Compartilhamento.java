package com.neo.neoagro.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "tb_compartilhamento")
@Getter @Setter
public class Compartilhamento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @ManyToOne(optional = false) private Usuario agricultor;
    @ManyToOne(optional = false) private Usuario agronomo;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "tb_compartilhamento_modulo")
    private Set<String> modulos = new HashSet<>();
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "tb_compartilhamento_terreno")
    private Set<Integer> terrenos = new HashSet<>();
    private boolean todosTerrenos;
    @Column(nullable = false) private String permissao;
    private LocalDate inicioRegistros;
    private LocalDate fimRegistros;
    @Column(nullable = false) private Instant expiraEm;
    @Column(nullable = false) private Instant criadoEm;
    private Instant revogadoEm;
}
