package com.neo.neoagro.repositories;

import com.neo.neoagro.models.Semente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SementeRepository extends JpaRepository<Semente, Integer> {
    java.util.List<Semente> findAllByUsuario_Id(Integer usuarioId);
}
