package com.neo.neoagro.repositories;

import com.neo.neoagro.models.AplicacaoFertilizante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AplicacaoFertilizanteRepository extends JpaRepository<AplicacaoFertilizante, Integer> {
    boolean existsByPlantacao_Id(Integer plantacaoId);
    java.util.List<AplicacaoFertilizante> findAllByTerreno_Usuario_Id(Integer usuarioId);
}
