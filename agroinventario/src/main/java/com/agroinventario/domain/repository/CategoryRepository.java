package com.agroinventario.domain.repository;

import com.agroinventario.domain.entity.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para operaciones de base de datos sobre Categorías.
 * Extiende JpaRepository aplicando DIP: los servicios dependen de esta interfaz, no de la implementación.
 */
@Repository
public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {

    List<CategoryEntity> findByActivaTrue();

    Optional<CategoryEntity> findByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCase(String nombre);
}
