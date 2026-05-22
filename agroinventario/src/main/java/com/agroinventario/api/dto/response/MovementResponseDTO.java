package com.agroinventario.api.dto.response;

import com.agroinventario.domain.entity.MovementEntity.MovementType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovementResponseDTO {
    private Long id;
    private MovementType tipo;
    private Integer cantidad;
    private String observaciones;
    private LocalDateTime fechaHora;
    private Long productoId;
    private String productoNombre;
    private String usuarioUsername;
    private LocalDateTime fechaRegistro;
}
