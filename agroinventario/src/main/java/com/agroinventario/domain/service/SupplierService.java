package com.agroinventario.domain.service;

import com.agroinventario.api.dto.request.SupplierRequestDTO;
import com.agroinventario.api.dto.response.SupplierResponseDTO;

import java.util.List;

public interface SupplierService {
    List<SupplierResponseDTO> findAll();
    SupplierResponseDTO findById(Long id);
    SupplierResponseDTO create(SupplierRequestDTO request);
    SupplierResponseDTO update(Long id, SupplierRequestDTO request);
    void delete(Long id);
}
