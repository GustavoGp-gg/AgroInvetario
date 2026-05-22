package com.agroinventario.api.controller;

import com.agroinventario.api.dto.request.MovementRequestDTO;
import com.agroinventario.api.dto.response.ApiResponse;
import com.agroinventario.api.dto.response.MovementResponseDTO;
import com.agroinventario.domain.entity.MovementEntity.MovementType;
import com.agroinventario.domain.service.MovementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Controlador REST para movimientos de inventario (entradas y salidas).
 * Aplica RN-01: stock nunca negativo. RN-07: movimientos inmutables.
 */
@RestController
@RequestMapping("/movimientos")
@RequiredArgsConstructor
@Tag(name = "Movimientos de Inventario", description = "Registro de entradas y salidas del inventario")
@SecurityRequirement(name = "bearerAuth")
public class MovementController {

    private final MovementService movementService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','ALMACENISTA')")
    @Operation(
        summary = "Registrar movimiento de inventario",
        description = "Registra una ENTRADA o SALIDA. RN-01: las salidas no pueden exceder el stock disponible."
    )
    public ResponseEntity<ApiResponse<MovementResponseDTO>> register(
            @Valid @RequestBody MovementRequestDTO request,
            Authentication authentication) {
        String username = authentication.getName();
        MovementResponseDTO dto = movementService.registerMovement(request, username);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Movimiento registrado exitosamente", dto));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','ALMACENISTA','CONSULTOR')")
    @Operation(summary = "Listar todos los movimientos de inventario")
    public ResponseEntity<ApiResponse<List<MovementResponseDTO>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Movimientos obtenidos", movementService.findAll()));
    }

    @GetMapping("/producto/{productoId}")
    @PreAuthorize("hasAnyRole('ADMIN','ALMACENISTA','CONSULTOR')")
    @Operation(summary = "Listar movimientos por producto")
    public ResponseEntity<ApiResponse<List<MovementResponseDTO>>> getByProducto(
            @PathVariable Long productoId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Movimientos del producto obtenidos",
                movementService.findByProducto(productoId)));
    }

    @GetMapping("/reporte")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Reporte de movimientos por rango de fechas (Solo ADMIN)",
        description = "Filtra movimientos por tipo y rango de fechas. Formato de fecha: yyyy-MM-dd'T'HH:mm:ss"
    )
    public ResponseEntity<ApiResponse<List<MovementResponseDTO>>> getReporte(
            @RequestParam(required = false) MovementType tipo,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {

        if (inicio.isAfter(fin)) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("La fecha de inicio no puede ser posterior a la fecha fin"));
        }
        List<MovementResponseDTO> reporte = movementService.getReporte(tipo, inicio, fin);
        return ResponseEntity.ok(ApiResponse.success(
                "Reporte generado: " + reporte.size() + " movimiento(s) encontrado(s)", reporte));
    }
}
