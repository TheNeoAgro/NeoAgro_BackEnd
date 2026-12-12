package com.neo.neoagro.repositories;

import com.neo.neoagro.models.Anotacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AnotacaoRepository extends JpaRepository<Anotacao, Integer> {
    java.util.List<Anotacao> findAllByTerreno_Usuario_Id(Integer usuarioId);
}
