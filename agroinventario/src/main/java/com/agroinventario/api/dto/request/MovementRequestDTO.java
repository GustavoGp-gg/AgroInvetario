package com.agroinventario.api.dto.request;

import com.agroinventario.domain.entity.MovementEntity.MovementType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovementRequestDTO {

    @NotNull(message = "El tipo de movimiento es obligatorio (ENTRADA o SALIDA)")
    private MovementType tipo;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    private Integer cantidad;

    @Size(max = 500)
    private String observaciones;

    @NotNull(message = "El ID del producto es obligatorio")
    private Long productoId;
}
