package com.neo.neoagro.repositories;

import com.neo.neoagro.models.AnaliseSolo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AnaliseSoloRepository extends JpaRepository<AnaliseSolo, Integer> {
    java.util.List<AnaliseSolo> findAllByTerreno_Usuario_Id(Integer usuarioId);
}
