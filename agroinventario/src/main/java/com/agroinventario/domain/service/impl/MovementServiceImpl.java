package com.agroinventario.domain.service.impl;

import com.agroinventario.api.dto.request.MovementRequestDTO;
import com.agroinventario.api.dto.response.MovementResponseDTO;
import com.agroinventario.domain.entity.MovementEntity;
import com.agroinventario.domain.entity.MovementEntity.MovementType;
import com.agroinventario.domain.entity.ProductEntity;
import com.agroinventario.domain.entity.UserEntity;
import com.agroinventario.domain.repository.MovementRepository;
import com.agroinventario.domain.repository.ProductRepository;
import com.agroinventario.domain.repository.UserRepository;
import com.agroinventario.domain.service.MovementService;
import com.agroinventario.exception.BusinessRuleException;
import com.agroinventario.exception.InsufficientStockException;
import com.agroinventario.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio de Movimientos de Inventario.
 * Aplica reglas de negocio RN-01 (stock no negativo) y RN-07 (inmutabilidad).
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MovementServiceImpl implements MovementService {

    private final MovementRepository movementRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Override
    public MovementResponseDTO registerMovement(MovementRequestDTO request, String username) {
        ProductEntity producto = productRepository.findById(request.getProductoId())
                .orElseThrow(() -> new ResourceNotFoundException("Producto", request.getProductoId()));

        if (!producto.getActivo()) {
            throw new BusinessRuleException(
                    "No se pueden registrar movimientos para un producto inactivo: " + producto.getNombre());
        }

        if (request.getTipo() == MovementType.SALIDA) {
            // RN-01: Stock nunca negativo
            if (producto.getStockActual() < request.getCantidad()) {
                throw new InsufficientStockException(
                        "Stock insuficiente para el producto '" + producto.getNombre() + "'. " +
                        "Disponible: " + producto.getStockActual() + " | Solicitado: " + request.getCantidad());
            }
            producto.setStockActual(producto.getStockActual() - request.getCantidad());
        } else {
            producto.setStockActual(producto.getStockActual() + request.getCantidad());
        }

        productRepository.save(producto);

        UserEntity usuario = userRepository.findByUsername(username).orElse(null);

        MovementEntity movement = MovementEntity.builder()
                .tipo(request.getTipo())
                .cantidad(request.getCantidad())
                .observaciones(request.getObservaciones())
                .fechaHora(LocalDateTime.now())
                .producto(producto)
                .usuario(usuario)
                .build();

        MovementEntity saved = movementRepository.save(movement);
        log.info("Movimiento registrado: {} de {} unidades de '{}' por usuario '{}'",
                request.getTipo(), request.getCantidad(), producto.getNombre(), username);

        return toDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovementResponseDTO> findAll() {
        return movementRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovementResponseDTO> findByProducto(Long productoId) {
        return movementRepository.findByProductoIdOrderByFechaHoraDesc(productoId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovementResponseDTO> getReporte(MovementType tipo, LocalDateTime inicio, LocalDateTime fin) {
        return movementRepository.findReporte(tipo, inicio, fin)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    private MovementResponseDTO toDTO(MovementEntity entity) {
        return MovementResponseDTO.builder()
                .id(entity.getId())
                .tipo(entity.getTipo())
                .cantidad(entity.getCantidad())
                .observaciones(entity.getObservaciones())
                .fechaHora(entity.getFechaHora())
                .productoId(entity.getProducto() != null ? entity.getProducto().getId() : null)
                .productoNombre(entity.getProducto() != null ? entity.getProducto().getNombre() : null)
                .usuarioUsername(entity.getUsuario() != null ? entity.getUsuario().getUsername() : "sistema")
                .fechaRegistro(entity.getFechaRegistro())
                .build();
    }
}
