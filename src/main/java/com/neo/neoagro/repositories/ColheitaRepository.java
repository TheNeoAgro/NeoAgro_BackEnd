package com.neo.neoagro.repositories;

import com.neo.neoagro.models.Colheita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ColheitaRepository extends JpaRepository<Colheita, Integer> {
    boolean existsByPlantacao_Id(Integer plantacaoId);
    java.util.List<Colheita> findAllByTerreno_Usuario_Id(Integer usuarioId);
}
