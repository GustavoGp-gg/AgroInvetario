package com.agroinventario.domain.repository;

import com.agroinventario.domain.entity.MovementEntity;
import com.agroinventario.domain.entity.MovementEntity.MovementType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MovementRepository extends JpaRepository<MovementEntity, Long> {

    List<MovementEntity> findByProductoIdOrderByFechaHoraDesc(Long productoId);

    List<MovementEntity> findByTipoOrderByFechaHoraDesc(MovementType tipo);

    @Query("SELECT m FROM MovementEntity m WHERE " +
           "(:tipo IS NULL OR m.tipo = :tipo) AND " +
           "m.fechaHora BETWEEN :inicio AND :fin " +
           "ORDER BY m.fechaHora DESC")
    List<MovementEntity> findReporte(
            @Param("tipo") MovementType tipo,
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin
    );

    boolean existsByProductoId(Long productoId);
}
