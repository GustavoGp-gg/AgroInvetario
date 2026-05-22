package com.agroinventario.service;

import com.agroinventario.api.dto.request.CategoryRequestDTO;
import com.agroinventario.api.dto.response.CategoryResponseDTO;
import com.agroinventario.domain.entity.CategoryEntity;
import com.agroinventario.domain.repository.CategoryRepository;
import com.agroinventario.domain.service.impl.CategoryServiceImpl;
import com.agroinventario.exception.BusinessRuleException;
import com.agroinventario.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CategoryServiceImpl - Pruebas Unitarias")
class CategoryServiceTest {

    @Mock private CategoryRepository categoryRepository;
    @InjectMocks private CategoryServiceImpl categoryService;

    private CategoryEntity fertilizantes;

    @BeforeEach
    void setUp() {
        fertilizantes = CategoryEntity.builder()
                .id(1L).nombre("Fertilizantes")
                .descripcion("Abonos y nutrientes").activa(true).build();
    }

    @Test
    @DisplayName("findAll: debe retornar todas las categorías activas")
    void debeRetornarCategoriasActivas() {
        when(categoryRepository.findByActivaTrue()).thenReturn(List.of(fertilizantes));
        List<CategoryResponseDTO> result = categoryService.findAll();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getNombre()).isEqualTo("Fertilizantes");
    }

    @Test
    @DisplayName("create: debe crear categoría con nombre único")
    void debeCrearCategoriaConNombreUnico() {
        CategoryRequestDTO request = new CategoryRequestDTO("Semillas", "Semillas certificadas");
        when(categoryRepository.existsByNombreIgnoreCase("Semillas")).thenReturn(false);
        when(categoryRepository.save(any())).thenAnswer(inv -> {
            CategoryEntity c = inv.getArgument(0); c.setId(2L); return c;
        });
        CategoryResponseDTO result = categoryService.create(request);
        assertThat(result.getNombre()).isEqualTo("Semillas");
        verify(categoryRepository).save(any());
    }

    @Test
    @DisplayName("create: debe lanzar BusinessRuleException si el nombre ya existe")
    void debeLanzarExcepcionSiNombreDuplicado() {
        CategoryRequestDTO request = new CategoryRequestDTO("Fertilizantes", "Desc");
        when(categoryRepository.existsByNombreIgnoreCase("Fertilizantes")).thenReturn(true);
        assertThrows(BusinessRuleException.class, () -> categoryService.create(request));
        verify(categoryRepository, never()).save(any());
    }

    @Test
    @DisplayName("delete: debe desactivar categoría en lugar de eliminarla")
    void debeDesactivarEnVezDeEliminar() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(fertilizantes));
        when(categoryRepository.save(any())).thenReturn(fertilizantes);
        categoryService.delete(1L);
        verify(categoryRepository, never()).deleteById(anyLong());
        verify(categoryRepository).save(argThat(c -> !c.getActiva()));
    }

    @Test
    @DisplayName("findById: debe lanzar ResourceNotFoundException para ID inexistente")
    void debeLanzarExcepcionParaIdInexistente() {
        when(categoryRepository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> categoryService.findById(404L));
    }
}
