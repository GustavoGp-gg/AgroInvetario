package com.agroinventario.domain.service;

import com.agroinventario.api.dto.request.ProductRequestDTO;
import com.agroinventario.api.dto.response.ProductResponseDTO;

import java.util.List;

public interface ProductService {
    List<ProductResponseDTO> findAll(String nombre, Long categoriaId);
    ProductResponseDTO findById(Long id);
    ProductResponseDTO create(ProductRequestDTO request);
    ProductResponseDTO update(Long id, ProductRequestDTO request);
    void delete(Long id);
    List<ProductResponseDTO> findBelowMinimumStock();
}
