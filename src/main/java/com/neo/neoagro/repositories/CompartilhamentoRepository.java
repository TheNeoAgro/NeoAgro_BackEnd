package com.neo.neoagro.repositories;

import com.neo.neoagro.models.Compartilhamento;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import java.util.List;
import java.util.Optional;

public interface CompartilhamentoRepository extends JpaRepository<Compartilhamento, Integer> {
    List<Compartilhamento> findAllByAgricultor_IdOrderByCriadoEmDesc(Integer id);
    List<Compartilhamento> findAllByAgronomo_IdOrderByCriadoEmDesc(Integer id);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Compartilhamento c where c.id = :id")
    Optional<Compartilhamento> findBloqueadoById(Integer id);
}
