package com.neo.neoagro.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "tb_convite_acesso")
@Getter @Setter @NoArgsConstructor
public class ConviteAcesso {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(nullable = false, length = 254)
    private String email;
    @Column(nullable = false, length = 20)
    private String perfil;
    @JsonIgnore @Column(nullable = false, unique = true, length = 64)
    private String codigoHash;
    @JsonIgnore @ManyToOne
    private Usuario criadoPor;
    @Column(nullable = false)
    private Instant criadoEm;
    @Column(nullable = false)
    private Instant expiraEm;
    private Instant utilizadoEm;
    private Instant revogadoEm;
    // Garante que a configuração inicial não recrie convites após consumo/revogação.
    @JsonIgnore @Column(unique = true)
    private String chaveInicial;
}
