package com.agroinventario.domain.repository;

import com.agroinventario.domain.entity.SupplierEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupplierRepository extends JpaRepository<SupplierEntity, Long> {

    List<SupplierEntity> findByActivoTrue();

    Optional<SupplierEntity> findByNit(String nit);

    boolean existsByNit(String nit);
}
