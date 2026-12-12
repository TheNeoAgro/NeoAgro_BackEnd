package com.neo.neoagro.repositories;

import com.neo.neoagro.models.AplicacaoAgrotoxico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AplicacaoAgrotoxicoRepository extends JpaRepository<AplicacaoAgrotoxico, Integer> {
    boolean existsByPlantacao_Id(Integer plantacaoId);
    java.util.List<AplicacaoAgrotoxico> findAllByTerreno_Usuario_Id(Integer usuarioId);
}
