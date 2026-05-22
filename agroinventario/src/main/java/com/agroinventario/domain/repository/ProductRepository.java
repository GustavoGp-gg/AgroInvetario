package com.agroinventario.domain.repository;

import com.agroinventario.domain.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio de Productos con soporte para consultas dinámicas (Specification).
 * Aplica ISP: solo expone métodos relevantes para el dominio de Producto.
 */
@Repository
public interface ProductRepository extends JpaRepository<ProductEntity, Long>,
        JpaSpecificationExecutor<ProductEntity> {

    List<ProductEntity> findByActivoTrue();

    List<ProductEntity> findByNombreContainingIgnoreCaseAndActivoTrue(String nombre);

    List<ProductEntity> findByCategoriaIdAndActivoTrue(Long categoriaId);

    List<ProductEntity> findByNombreContainingIgnoreCaseAndCategoriaIdAndActivoTrue(
            String nombre, Long categoriaId);

    /**
     * Retorna productos con stock actual <= stock mínimo (alertas críticas).
     * Regla de Negocio RN-06.
     */
    @Query("SELECT p FROM ProductEntity p WHERE p.stockActual <= p.stockMinimo AND p.activo = true")
    List<ProductEntity> findProductosBajoStockMinimo();

    boolean existsByNombreIgnoreCaseAndActivoTrue(String nombre);
}
