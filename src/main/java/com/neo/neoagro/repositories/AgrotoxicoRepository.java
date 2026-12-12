package com.neo.neoagro.repositories;

import com.neo.neoagro.models.Agrotoxico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AgrotoxicoRepository extends JpaRepository<Agrotoxico, Integer> {
    java.util.List<Agrotoxico> findAllByUsuario_Id(Integer usuarioId);
}
