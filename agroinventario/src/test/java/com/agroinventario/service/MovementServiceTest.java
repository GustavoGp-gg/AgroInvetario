package com.agroinventario.service;

import com.agroinventario.api.dto.request.MovementRequestDTO;
import com.agroinventario.api.dto.response.MovementResponseDTO;
import com.agroinventario.domain.entity.CategoryEntity;
import com.agroinventario.domain.entity.MovementEntity;
import com.agroinventario.domain.entity.MovementEntity.MovementType;
import com.agroinventario.domain.entity.ProductEntity;
import com.agroinventario.domain.entity.UserEntity;
import com.agroinventario.domain.repository.MovementRepository;
import com.agroinventario.domain.repository.ProductRepository;
import com.agroinventario.domain.repository.UserRepository;
import com.agroinventario.domain.service.impl.MovementServiceImpl;
import com.agroinventario.exception.BusinessRuleException;
import com.agroinventario.exception.InsufficientStockException;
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
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del servicio de Movimientos de Inventario.
 * Verifica: RN-01 (stock no negativo), lógica de entrada/salida y auditoría.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MovementServiceImpl - Pruebas Unitarias")
class MovementServiceTest {

    @Mock private MovementRepository movementRepository;
    @Mock private ProductRepository productRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private MovementServiceImpl movementService;

    private ProductEntity productoConStock;
    private ProductEntity productoSinStock;
    private UserEntity usuario;

    @BeforeEach
    void setUp() {
        CategoryEntity categoria = CategoryEntity.builder()
                .id(1L).nombre("Fertilizantes").activa(true).build();

        productoConStock = ProductEntity.builder()
                .id(1L).nombre("Urea 46%")
                .precioCosto(new BigDecimal("65000"))
                .precioVenta(new BigDecimal("78000"))
                .stockActual(50).stockMinimo(10)
                .activo(true).categoria(categoria).build();

        productoSinStock = ProductEntity.builder()
                .id(2L).nombre("DAP 18-46-0")
                .precioCosto(new BigDecimal("95000"))
                .precioVenta(new BigDecimal("115000"))
                .stockActual(3).stockMinimo(10)
                .activo(true).categoria(categoria).build();

        usuario = UserEntity.builder()
                .id(1L).username("almacenista")
                .email("almacen@test.com")
                .nombreCompleto("Juan García")
                .activo(true).build();
    }

    // ======================================================================
    // Tests de registerMovement() - ENTRADA
    // ======================================================================
    @Nested
    @DisplayName("registerMovement() - ENTRADA de mercancía")
    class EntradaTests {

        @Test
        @DisplayName("Debe registrar entrada y aumentar el stock correctamente")
        void debeRegistrarEntradaYAumentarStock() {
            // Arrange
            MovementRequestDTO request = MovementRequestDTO.builder()
                    .tipo(MovementType.ENTRADA)
                    .cantidad(30)
                    .productoId(1L)
                    .observaciones("Compra a Ferticol S.A.")
                    .build();

            when(productRepository.findById(1L)).thenReturn(Optional.of(productoConStock));
            when(userRepository.findByUsername("almacenista")).thenReturn(Optional.of(usuario));
            when(productRepository.save(any())).thenReturn(productoConStock);
            when(movementRepository.save(any())).thenAnswer(inv -> {
                MovementEntity m = inv.getArgument(0);
                m.setId(1L);
                return m;
            });

            // Act
            MovementResponseDTO result = movementService.registerMovement(request, "almacenista");

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getTipo()).isEqualTo(MovementType.ENTRADA);
            assertThat(result.getCantidad()).isEqualTo(30);
            // Stock debe haber aumentado de 50 a 80
            assertThat(productoConStock.getStockActual()).isEqualTo(80);
            verify(productRepository, times(1)).save(productoConStock);
            verify(movementRepository, times(1)).save(any(MovementEntity.class));
        }

        @Test
        @DisplayName("Debe registrar entrada con cantidad mínima de 1 unidad")
        void debeRegistrarEntradaConCantidadMinima() {
            // Arrange
            MovementRequestDTO request = MovementRequestDTO.builder()
                    .tipo(MovementType.ENTRADA).cantidad(1).productoId(1L).build();

            when(productRepository.findById(1L)).thenReturn(Optional.of(productoConStock));
            when(userRepository.findByUsername("admin")).thenReturn(Optional.empty());
            when(productRepository.save(any())).thenReturn(productoConStock);
            when(movementRepository.save(any())).thenAnswer(inv -> {
                MovementEntity m = inv.getArgument(0); m.setId(2L); return m;
            });

            // Act
            MovementResponseDTO result = movementService.registerMovement(request, "admin");

            // Assert
            assertThat(result.getCantidad()).isEqualTo(1);
            assertThat(productoConStock.getStockActual()).isEqualTo(51);
        }
    }

    // ======================================================================
    // Tests de registerMovement() - SALIDA
    // ======================================================================
    @Nested
    @DisplayName("registerMovement() - SALIDA de mercancía")
    class SalidaTests {

        @Test
        @DisplayName("Debe registrar salida y disminuir el stock correctamente")
        void debeRegistrarSalidaYDisminuirStock() {
            // Arrange
            MovementRequestDTO request = MovementRequestDTO.builder()
                    .tipo(MovementType.SALIDA)
                    .cantidad(20)
                    .productoId(1L)
                    .observaciones("Venta a agricultor Carlos Martínez")
                    .build();

            when(productRepository.findById(1L)).thenReturn(Optional.of(productoConStock));
            when(userRepository.findByUsername("almacenista")).thenReturn(Optional.of(usuario));
            when(productRepository.save(any())).thenReturn(productoConStock);
            when(movementRepository.save(any())).thenAnswer(inv -> {
                MovementEntity m = inv.getArgument(0); m.setId(3L); return m;
            });

            // Act
            MovementResponseDTO result = movementService.registerMovement(request, "almacenista");

            // Assert
            assertThat(result.getTipo()).isEqualTo(MovementType.SALIDA);
            // Stock debe haber bajado de 50 a 30
            assertThat(productoConStock.getStockActual()).isEqualTo(30);
            verify(productRepository).save(productoConStock);
        }

        @Test
        @DisplayName("RN-01: Debe lanzar InsufficientStockException cuando la salida supera el stock")
        void debeLanzarExcepcionCuandoSalidaSuperaStock() {
            // Arrange - stock = 3, se piden 10 → violación RN-01
            MovementRequestDTO request = MovementRequestDTO.builder()
                    .tipo(MovementType.SALIDA)
                    .cantidad(10)
                    .productoId(2L)
                    .build();

            when(productRepository.findById(2L)).thenReturn(Optional.of(productoSinStock));

            // Act & Assert
            InsufficientStockException ex = assertThrows(
                    InsufficientStockException.class,
                    () -> movementService.registerMovement(request, "almacenista")
            );

            assertThat(ex.getMessage()).contains("Stock insuficiente");
            assertThat(ex.getMessage()).contains("Disponible: 3");
            assertThat(ex.getMessage()).contains("Solicitado: 10");
            // Stock no debe haber cambiado
            assertThat(productoSinStock.getStockActual()).isEqualTo(3);
            verify(productRepository, never()).save(any());
            verify(movementRepository, never()).save(any());
        }

        @Test
        @DisplayName("RN-01: Debe permitir salida cuando cantidad = stock disponible (caso borde)")
        void debePermitirSalidaCuandoCantidadIgualAStock() {
            // Arrange - salida exactamente igual al stock: stock debe quedar en 0 (permitido)
            MovementRequestDTO request = MovementRequestDTO.builder()
                    .tipo(MovementType.SALIDA).cantidad(50).productoId(1L).build();

            when(productRepository.findById(1L)).thenReturn(Optional.of(productoConStock));
            when(userRepository.findByUsername("admin")).thenReturn(Optional.empty());
            when(productRepository.save(any())).thenReturn(productoConStock);
            when(movementRepository.save(any())).thenAnswer(inv -> {
                MovementEntity m = inv.getArgument(0); m.setId(5L); return m;
            });

            // Act & Assert - no debe lanzar excepción
            assertDoesNotThrow(() -> movementService.registerMovement(request, "admin"));
            assertThat(productoConStock.getStockActual()).isEqualTo(0);
        }

        @Test
        @DisplayName("Debe lanzar BusinessRuleException al registrar salida de producto inactivo")
        void debeLanzarExcepcionParaProductoInactivo() {
            // Arrange
            productoConStock.setActivo(false);
            MovementRequestDTO request = MovementRequestDTO.builder()
                    .tipo(MovementType.SALIDA).cantidad(5).productoId(1L).build();

            when(productRepository.findById(1L)).thenReturn(Optional.of(productoConStock));

            // Act & Assert
            assertThrows(BusinessRuleException.class,
                    () -> movementService.registerMovement(request, "almacenista"));
        }
    }

    // ======================================================================
    // Tests de findByProducto()
    // ======================================================================
    @Nested
    @DisplayName("findByProducto() - Historial por producto")
    class FindByProductoTests {

        @Test
        @DisplayName("Debe retornar el historial de movimientos de un producto")
        void debeRetornarHistorialDeMovimientos() {
            // Arrange
            MovementEntity mov1 = MovementEntity.builder()
                    .id(1L).tipo(MovementType.ENTRADA).cantidad(100)
                    .fechaHora(LocalDateTime.now().minusDays(5))
                    .producto(productoConStock).usuario(usuario).build();
            MovementEntity mov2 = MovementEntity.builder()
                    .id(2L).tipo(MovementType.SALIDA).cantidad(20)
                    .fechaHora(LocalDateTime.now().minusDays(2))
                    .producto(productoConStock).usuario(usuario).build();

            when(movementRepository.findByProductoIdOrderByFechaHoraDesc(1L))
                    .thenReturn(List.of(mov2, mov1));

            // Act
            List<MovementResponseDTO> result = movementService.findByProducto(1L);

            // Assert
            assertThat(result).hasSize(2);
            assertThat(result.get(0).getTipo()).isEqualTo(MovementType.SALIDA);
            assertThat(result.get(1).getTipo()).isEqualTo(MovementType.ENTRADA);
        }

        @Test
        @DisplayName("Debe retornar lista vacía para producto sin movimientos")
        void debeRetornarListaVaciaSinMovimientos() {
            // Arrange
            when(movementRepository.findByProductoIdOrderByFechaHoraDesc(99L))
                    .thenReturn(List.of());

            // Act
            List<MovementResponseDTO> result = movementService.findByProducto(99L);

            // Assert
            assertThat(result).isEmpty();
        }
    }

    // ======================================================================
    // Tests de getReporte()
    // ======================================================================
    @Nested
    @DisplayName("getReporte() - Reporte por rango de fechas")
    class ReporteTests {

        @Test
        @DisplayName("Debe generar reporte de movimientos en rango de fechas")
        void debeGenerarReporteEnRangoDeFechas() {
            // Arrange
            LocalDateTime inicio = LocalDateTime.now().minusDays(7);
            LocalDateTime fin = LocalDateTime.now();

            MovementEntity mov = MovementEntity.builder()
                    .id(1L).tipo(MovementType.ENTRADA).cantidad(50)
                    .fechaHora(LocalDateTime.now().minusDays(3))
                    .producto(productoConStock).usuario(usuario).build();

            when(movementRepository.findReporte(null, inicio, fin)).thenReturn(List.of(mov));

            // Act
            List<MovementResponseDTO> reporte = movementService.getReporte(null, inicio, fin);

            // Assert
            assertThat(reporte).hasSize(1);
            assertThat(reporte.get(0).getProductoNombre()).isEqualTo("Urea 46%");
            verify(movementRepository).findReporte(null, inicio, fin);
        }

        @Test
        @DisplayName("Debe generar reporte filtrado por tipo ENTRADA")
        void debeGenerarReporteFiltradoPorTipo() {
            // Arrange
            LocalDateTime inicio = LocalDateTime.now().minusDays(30);
            LocalDateTime fin = LocalDateTime.now();

            when(movementRepository.findReporte(MovementType.ENTRADA, inicio, fin))
                    .thenReturn(List.of());

            // Act
            List<MovementResponseDTO> reporte = movementService.getReporte(MovementType.ENTRADA, inicio, fin);

            // Assert
            assertThat(reporte).isEmpty();
            verify(movementRepository).findReporte(MovementType.ENTRADA, inicio, fin);
        }
    }
}
