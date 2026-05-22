package com.agroinventario.service;

import com.agroinventario.api.dto.request.ProductRequestDTO;
import com.agroinventario.api.dto.response.ProductResponseDTO;
import com.agroinventario.domain.entity.CategoryEntity;
import com.agroinventario.domain.entity.ProductEntity;
import com.agroinventario.domain.repository.CategoryRepository;
import com.agroinventario.domain.repository.MovementRepository;
import com.agroinventario.domain.repository.ProductRepository;
import com.agroinventario.domain.repository.SupplierRepository;
import com.agroinventario.domain.service.impl.ProductServiceImpl;
import com.agroinventario.exception.BusinessRuleException;
import com.agroinventario.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del servicio de Productos.
 * Utiliza JUnit 5 + Mockito para aislar dependencias.
 * Patrón AAA: Arrange - Act - Assert.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ProductServiceImpl - Pruebas Unitarias")
class ProductServiceTest {

    @Mock private ProductRepository productRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private SupplierRepository supplierRepository;
    @Mock private MovementRepository movementRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private CategoryEntity categoriaFertilizantes;
    private ProductEntity productoUrea;
    private ProductRequestDTO requestValido;

    @BeforeEach
    void setUp() {
        categoriaFertilizantes = CategoryEntity.builder()
                .id(1L).nombre("Fertilizantes").activa(true).build();

        productoUrea = ProductEntity.builder()
                .id(1L)
                .nombre("Urea 46% (Bulto 50 kg)")
                .descripcion("Fertilizante nitrogenado")
                .precioCosto(new BigDecimal("65000"))
                .precioVenta(new BigDecimal("78000"))
                .stockActual(120)
                .stockMinimo(15)
                .unidadMedida("Bulto")
                .activo(true)
                .categoria(categoriaFertilizantes)
                .build();

        requestValido = ProductRequestDTO.builder()
                .nombre("Urea 46% (Bulto 50 kg)")
                .descripcion("Fertilizante nitrogenado")
                .precioCosto(new BigDecimal("65000"))
                .precioVenta(new BigDecimal("78000"))
                .stockActual(100)
                .stockMinimo(15)
                .unidadMedida("Bulto")
                .categoriaId(1L)
                .build();
    }

    // ======================================================================
    // Tests de findAll()
    // ======================================================================
    @Nested
    @DisplayName("findAll() - Listar productos")
    class FindAllTests {

        @Test
        @DisplayName("Debe retornar lista de productos activos sin filtros")
        void debeRetornarTodosLosProductosActivos() {
            // Arrange
            when(productRepository.findByActivoTrue()).thenReturn(List.of(productoUrea));

            // Act
            List<ProductResponseDTO> result = productService.findAll(null, null);

            // Assert
            assertThat(result).isNotNull().hasSize(1);
            assertThat(result.get(0).getNombre()).isEqualTo("Urea 46% (Bulto 50 kg)");
            verify(productRepository, times(1)).findByActivoTrue();
        }

        @Test
        @DisplayName("Debe filtrar productos por nombre cuando se proporciona")
        void debeFilterPorNombre() {
            // Arrange
            when(productRepository.findByNombreContainingIgnoreCaseAndActivoTrue("urea"))
                    .thenReturn(List.of(productoUrea));

            // Act
            List<ProductResponseDTO> result = productService.findAll("urea", null);

            // Assert
            assertThat(result).hasSize(1);
            verify(productRepository).findByNombreContainingIgnoreCaseAndActivoTrue("urea");
        }

        @Test
        @DisplayName("Debe retornar lista vacía cuando no hay productos")
        void debeRetornarListaVaciaSinProductos() {
            // Arrange
            when(productRepository.findByActivoTrue()).thenReturn(List.of());

            // Act
            List<ProductResponseDTO> result = productService.findAll(null, null);

            // Assert
            assertThat(result).isEmpty();
        }
    }

    // ======================================================================
    // Tests de findById()
    // ======================================================================
    @Nested
    @DisplayName("findById() - Buscar producto por ID")
    class FindByIdTests {

        @Test
        @DisplayName("Debe retornar el producto cuando el ID existe")
        void debeRetornarProductoCuandoExiste() {
            // Arrange
            when(productRepository.findById(1L)).thenReturn(Optional.of(productoUrea));

            // Act
            ProductResponseDTO result = productService.findById(1L);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getNombre()).isEqualTo("Urea 46% (Bulto 50 kg)");
        }

        @Test
        @DisplayName("Debe lanzar ResourceNotFoundException cuando el ID no existe")
        void debeLanzarExcepcionCuandoProductoNoExiste() {
            // Arrange
            when(productRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            ResourceNotFoundException ex = assertThrows(
                    ResourceNotFoundException.class,
                    () -> productService.findById(999L)
            );
            assertThat(ex.getMessage()).contains("999");
        }

        @Test
        @DisplayName("Debe lanzar excepción cuando el producto está inactivo")
        void debeLanzarExcepcionParaProductoInactivo() {
            // Arrange
            productoUrea.setActivo(false);
            when(productRepository.findById(1L)).thenReturn(Optional.of(productoUrea));

            // Act & Assert
            assertThrows(ResourceNotFoundException.class, () -> productService.findById(1L));
        }
    }

    // ======================================================================
    // Tests de create()
    // ======================================================================
    @Nested
    @DisplayName("create() - Crear producto")
    class CreateTests {

        @Test
        @DisplayName("Debe crear producto exitosamente con datos válidos")
        void debeCrearProductoExitosamente() {
            // Arrange
            when(categoryRepository.findById(1L)).thenReturn(Optional.of(categoriaFertilizantes));
            when(productRepository.save(any(ProductEntity.class))).thenAnswer(invocation -> {
                ProductEntity p = invocation.getArgument(0);
                p.setId(10L);
                return p;
            });

            // Act
            ProductResponseDTO result = productService.create(requestValido);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(10L);
            assertThat(result.getNombre()).isEqualTo("Urea 46% (Bulto 50 kg)");
            assertThat(result.getPrecioVenta()).isGreaterThan(result.getPrecioCosto());
            verify(productRepository, times(1)).save(any(ProductEntity.class));
        }

        @Test
        @DisplayName("RN-02: Debe lanzar BusinessRuleException cuando precioVenta < precioCosto")
        void debeLanzarExcepcionCuandoPrecioVentaMenorQueCosto() {
            // Arrange - RN-02 violada
            ProductRequestDTO requestInvalido = ProductRequestDTO.builder()
                    .nombre("Producto Inválido")
                    .precioCosto(new BigDecimal("80000"))
                    .precioVenta(new BigDecimal("60000"))  // Precio de venta menor al costo
                    .stockActual(50)
                    .stockMinimo(10)
                    .categoriaId(1L)
                    .build();

            // Act & Assert
            BusinessRuleException ex = assertThrows(
                    BusinessRuleException.class,
                    () -> productService.create(requestInvalido)
            );
            assertThat(ex.getMessage()).contains("precio de venta");
        }

        @Test
        @DisplayName("Debe lanzar ResourceNotFoundException cuando la categoría no existe")
        void debeLanzarExcepcionCuandoCategoriaNoExiste() {
            // Arrange
            when(categoryRepository.findById(999L)).thenReturn(Optional.empty());
            requestValido.setCategoriaId(999L);

            // Act & Assert
            assertThrows(ResourceNotFoundException.class, () -> productService.create(requestValido));
        }

        @Test
        @DisplayName("Debe permitir crear producto cuando precioVenta = precioCosto (borde)")
        void debePermitirCrearCuandoPreciosIguales() {
            // Arrange - caso borde: precios iguales están permitidos
            requestValido.setPrecioVenta(new BigDecimal("65000")); // igual al costo
            when(categoryRepository.findById(1L)).thenReturn(Optional.of(categoriaFertilizantes));
            when(productRepository.save(any())).thenAnswer(inv -> {
                ProductEntity p = inv.getArgument(0);
                p.setId(2L);
                return p;
            });

            // Act & Assert - no debe lanzar excepción
            assertDoesNotThrow(() -> productService.create(requestValido));
        }
    }

    // ======================================================================
    // Tests de findBelowMinimumStock()
    // ======================================================================
    @Nested
    @DisplayName("findBelowMinimumStock() - Alertas de stock mínimo")
    class StockAlertTests {

        @Test
        @DisplayName("Debe retornar productos con stock crítico")
        void debeRetornarProductosConStockCritico() {
            // Arrange
            ProductEntity productoCritico = ProductEntity.builder()
                    .id(2L).nombre("DAP 18-46-0")
                    .precioCosto(new BigDecimal("95000"))
                    .precioVenta(new BigDecimal("115000"))
                    .stockActual(8).stockMinimo(10)  // stock < mínimo
                    .activo(true).categoria(categoriaFertilizantes).build();

            when(productRepository.findProductosBajoStockMinimo())
                    .thenReturn(List.of(productoCritico));

            // Act
            List<ProductResponseDTO> alertas = productService.findBelowMinimumStock();

            // Assert
            assertThat(alertas).hasSize(1);
            assertThat(alertas.get(0).getStockCritico()).isTrue();
            assertThat(alertas.get(0).getStockActual()).isLessThanOrEqualTo(alertas.get(0).getStockMinimo());
        }

        @Test
        @DisplayName("Debe retornar lista vacía cuando no hay stock crítico")
        void debeRetornarListaVaciaSinStockCritico() {
            // Arrange
            when(productRepository.findProductosBajoStockMinimo()).thenReturn(List.of());

            // Act
            List<ProductResponseDTO> alertas = productService.findBelowMinimumStock();

            // Assert
            assertThat(alertas).isEmpty();
        }
    }

    // ======================================================================
    // Tests de delete()
    // ======================================================================
    @Nested
    @DisplayName("delete() - Desactivar producto")
    class DeleteTests {

        @Test
        @DisplayName("RN-08: Debe marcar el producto como inactivo en lugar de eliminarlo")
        void debeDesactivarProductoEnVezDeEliminar() {
            // Arrange
            when(productRepository.findById(1L)).thenReturn(Optional.of(productoUrea));
            when(productRepository.save(any())).thenReturn(productoUrea);

            // Act
            productService.delete(1L);

            // Assert
            verify(productRepository, never()).deleteById(anyLong());
            verify(productRepository, times(1)).save(argThat(p -> !p.getActivo()));
        }

        @Test
        @DisplayName("Debe lanzar ResourceNotFoundException al eliminar producto inexistente")
        void debeLanzarExcepcionAlEliminarProductoInexistente() {
            // Arrange
            when(productRepository.findById(404L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(ResourceNotFoundException.class, () -> productService.delete(404L));
        }
    }
}
