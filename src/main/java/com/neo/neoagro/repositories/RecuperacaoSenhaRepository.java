package com.neo.neoagro.repositories;

import com.neo.neoagro.models.RecuperacaoSenha;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.Optional;

public interface RecuperacaoSenhaRepository extends JpaRepository<RecuperacaoSenha, Integer> {
    Optional<RecuperacaoSenha> findByTokenHash(String hash);
    // Consumo atômico: duas requisições concorrentes não podem usar o mesmo link.
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update RecuperacaoSenha r set r.usadoEm = :agora where r.tokenHash = :hash and r.usadoEm is null and r.expiraEm > :agora")
    int consumir(@Param("hash") String hash, @Param("agora") Instant agora);
}
