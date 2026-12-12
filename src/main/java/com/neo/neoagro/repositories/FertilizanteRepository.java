package com.neo.neoagro.repositories;

import com.neo.neoagro.models.Fertilizante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FertilizanteRepository extends JpaRepository<Fertilizante, Integer> {
    java.util.List<Fertilizante> findAllByUsuario_Id(Integer usuarioId);
}
