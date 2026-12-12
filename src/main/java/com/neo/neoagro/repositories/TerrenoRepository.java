package com.neo.neoagro.repositories;

import com.neo.neoagro.models.Terreno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TerrenoRepository extends JpaRepository<Terreno, Integer> {
    java.util.List<Terreno> findAllByUsuario_Id(Integer usuarioId);
}
