package com.neo.neoagro.repositories;

import com.neo.neoagro.models.ConviteAcesso;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface ConviteAcessoRepository extends JpaRepository<ConviteAcesso, Integer> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ConviteAcesso> findByCodigoHash(String codigoHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from ConviteAcesso c where c.id = :id")
    Optional<ConviteAcesso> bloquearPorId(@Param("id") Integer id);

    List<ConviteAcesso> findTop100ByOrderByCriadoEmDesc();
    boolean existsByChaveInicial(String chaveInicial);
}
