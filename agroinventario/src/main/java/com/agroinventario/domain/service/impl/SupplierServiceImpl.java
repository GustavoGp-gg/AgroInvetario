package com.agroinventario.domain.service.impl;

import com.agroinventario.api.dto.request.SupplierRequestDTO;
import com.agroinventario.api.dto.response.SupplierResponseDTO;
import com.agroinventario.domain.entity.SupplierEntity;
import com.agroinventario.domain.repository.SupplierRepository;
import com.agroinventario.domain.service.SupplierService;
import com.agroinventario.exception.BusinessRuleException;
import com.agroinventario.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository;

    @Override
    @Transactional(readOnly = true)
    public List<SupplierResponseDTO> findAll() {
        return supplierRepository.findByActivoTrue()
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public SupplierResponseDTO findById(Long id) {
        return toDTO(findOrThrow(id));
    }

    @Override
    public SupplierResponseDTO create(SupplierRequestDTO request) {
        if (request.getNit() != null && supplierRepository.existsByNit(request.getNit())) {
            throw new BusinessRuleException("Ya existe un proveedor con el NIT: " + request.getNit());
        }
        SupplierEntity entity = SupplierEntity.builder()
                .nombre(request.getNombre())
                .nit(request.getNit())
                .telefono(request.getTelefono())
                .email(request.getEmail())
                .direccion(request.getDireccion())
                .build();
        SupplierEntity saved = supplierRepository.save(entity);
        log.info("Proveedor creado: {}", saved.getNombre());
        return toDTO(saved);
    }

    @Override
    public SupplierResponseDTO update(Long id, SupplierRequestDTO request) {
        SupplierEntity supplier = findOrThrow(id);
        supplier.setNombre(request.getNombre());
        supplier.setTelefono(request.getTelefono());
        supplier.setEmail(request.getEmail());
        supplier.setDireccion(request.getDireccion());
        return toDTO(supplierRepository.save(supplier));
    }

    @Override
    public void delete(Long id) {
        SupplierEntity supplier = findOrThrow(id);
        supplier.setActivo(false);
        supplierRepository.save(supplier);
        log.info("Proveedor desactivado: {}", supplier.getNombre());
    }

    private SupplierEntity findOrThrow(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Proveedor", id));
    }

    private SupplierResponseDTO toDTO(SupplierEntity e) {
        return SupplierResponseDTO.builder()
                .id(e.getId()).nombre(e.getNombre()).nit(e.getNit())
                .telefono(e.getTelefono()).email(e.getEmail())
                .direccion(e.getDireccion()).activo(e.getActivo())
                .fechaCreacion(e.getFechaCreacion()).build();
    }
}
