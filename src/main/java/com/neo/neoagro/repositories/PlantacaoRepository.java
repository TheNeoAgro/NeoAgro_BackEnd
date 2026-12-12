package com.neo.neoagro.repositories;

import com.neo.neoagro.models.Plantacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlantacaoRepository extends JpaRepository<Plantacao, Integer> {
    java.util.List<Plantacao> findAllByTerreno_Usuario_Id(Integer usuarioId);
}
