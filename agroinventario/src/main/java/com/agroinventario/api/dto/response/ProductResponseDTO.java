package com.agroinventario.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponseDTO {
    private Long id;
    private String nombre;
    private String descripcion;
    private BigDecimal precioCosto;
    private BigDecimal precioVenta;
    private Integer stockActual;
    private Integer stockMinimo;
    private String unidadMedida;
    private Boolean activo;
    private Boolean stockCritico;
    private CategoryResponseDTO categoria;
    private SupplierResponseDTO proveedor;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
}
