package com.agroinventario.domain.service.impl;

import com.agroinventario.api.dto.request.CategoryRequestDTO;
import com.agroinventario.api.dto.response.CategoryResponseDTO;
import com.agroinventario.domain.entity.CategoryEntity;
import com.agroinventario.domain.repository.CategoryRepository;
import com.agroinventario.domain.service.CategoryService;
import com.agroinventario.exception.BusinessRuleException;
import com.agroinventario.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de Categorías.
 * Aplica SRP: solo gestiona la lógica de negocio de categorías.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> findAll() {
        return categoryRepository.findByActivaTrue()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponseDTO findById(Long id) {
        CategoryEntity category = findOrThrow(id);
        return toDTO(category);
    }

    @Override
    public CategoryResponseDTO create(CategoryRequestDTO request) {
        if (categoryRepository.existsByNombreIgnoreCase(request.getNombre())) {
            throw new BusinessRuleException(
                    "Ya existe una categoría con el nombre: " + request.getNombre());
        }
        CategoryEntity entity = CategoryEntity.builder()
                .nombre(request.getNombre())
                .descripcion(request.getDescripcion())
                .build();
        CategoryEntity saved = categoryRepository.save(entity);
        log.info("Categoría creada: {}", saved.getNombre());
        return toDTO(saved);
    }

    @Override
    public CategoryResponseDTO update(Long id, CategoryRequestDTO request) {
        CategoryEntity category = findOrThrow(id);

        if (!category.getNombre().equalsIgnoreCase(request.getNombre()) &&
                categoryRepository.existsByNombreIgnoreCase(request.getNombre())) {
            throw new BusinessRuleException(
                    "Ya existe una categoría con el nombre: " + request.getNombre());
        }

        category.setNombre(request.getNombre());
        category.setDescripcion(request.getDescripcion());
        return toDTO(categoryRepository.save(category));
    }

    @Override
    public void delete(Long id) {
        CategoryEntity category = findOrThrow(id);
        category.setActiva(false);
        categoryRepository.save(category);
        log.info("Categoría desactivada: {}", category.getNombre());
    }

    private CategoryEntity findOrThrow(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría", id));
    }

    private CategoryResponseDTO toDTO(CategoryEntity entity) {
        return CategoryResponseDTO.builder()
                .id(entity.getId())
                .nombre(entity.getNombre())
                .descripcion(entity.getDescripcion())
                .activa(entity.getActiva())
                .fechaCreacion(entity.getFechaCreacion())
                .build();
    }
}
