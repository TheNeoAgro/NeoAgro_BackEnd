package com.neo.neoagro.models;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity @Table(name = "tb_recuperacao_senha")
@Getter @Setter @NoArgsConstructor
public class RecuperacaoSenha {
    // Uma única solicitação vigente por conta; não modifica os cadastros agrícolas.
    @Id private Integer usuarioId;
    @Column(nullable = false, unique = true, length = 64) private String tokenHash;
    @Column(nullable = false) private String senhaHash;
    @Column(nullable = false) private Instant expiraEm;
    private Instant usadoEm;
}
