package com.agroinventario.domain.service;

import com.agroinventario.api.dto.request.MovementRequestDTO;
import com.agroinventario.api.dto.response.MovementResponseDTO;
import com.agroinventario.domain.entity.MovementEntity.MovementType;

import java.time.LocalDateTime;
import java.util.List;

public interface MovementService {
    MovementResponseDTO registerMovement(MovementRequestDTO request, String username);
    List<MovementResponseDTO> findAll();
    List<MovementResponseDTO> findByProducto(Long productoId);
    List<MovementResponseDTO> getReporte(MovementType tipo, LocalDateTime inicio, LocalDateTime fin);
}
