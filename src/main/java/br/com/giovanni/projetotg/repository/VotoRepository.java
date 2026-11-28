package br.com.giovanni.projetotg.repository;

import br.com.giovanni.projetotg.model.Voto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface VotoRepository extends JpaRepository<Voto, Long> {
    Optional<Voto> findByUsuarioIdAndProdutoId(UUID usuarioId, long produtoId);
    @Modifying
    @Query("DELETE FROM Voto v WHERE v.produto.id = :produtoId")
    void deleteByProdutoId(@Param("produtoId") long produtoId);
}
