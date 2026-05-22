package com.agroinventario.domain.service;

import com.agroinventario.api.dto.request.CategoryRequestDTO;
import com.agroinventario.api.dto.response.CategoryResponseDTO;

import java.util.List;

/**
 * Contrato del servicio de Categorías.
 * Aplica ISP: interfaz específica para el dominio de categorías.
 * Aplica DIP: los controladores dependen de esta abstracción.
 */
public interface CategoryService {
    List<CategoryResponseDTO> findAll();
    CategoryResponseDTO findById(Long id);
    CategoryResponseDTO create(CategoryRequestDTO request);
    CategoryResponseDTO update(Long id, CategoryRequestDTO request);
    void delete(Long id);
}
