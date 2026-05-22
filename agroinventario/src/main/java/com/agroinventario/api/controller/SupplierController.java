package com.agroinventario.api.controller;

import com.agroinventario.api.dto.request.SupplierRequestDTO;
import com.agroinventario.api.dto.response.ApiResponse;
import com.agroinventario.api.dto.response.SupplierResponseDTO;
import com.agroinventario.domain.service.SupplierService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/proveedores")
@RequiredArgsConstructor
@Tag(name = "Proveedores", description = "Gestión del directorio de proveedores")
@SecurityRequirement(name = "bearerAuth")
public class SupplierController {

    private final SupplierService supplierService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','ALMACENISTA','CONSULTOR')")
    @Operation(summary = "Listar proveedores activos")
    public ResponseEntity<ApiResponse<List<SupplierResponseDTO>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Proveedores obtenidos", supplierService.findAll()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ALMACENISTA','CONSULTOR')")
    @Operation(summary = "Obtener proveedor por ID")
    public ResponseEntity<ApiResponse<SupplierResponseDTO>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Proveedor encontrado", supplierService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear proveedor (Solo ADMIN)")
    public ResponseEntity<ApiResponse<SupplierResponseDTO>> create(
            @Valid @RequestBody SupplierRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Proveedor creado exitosamente", supplierService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar proveedor (Solo ADMIN)")
    public ResponseEntity<ApiResponse<SupplierResponseDTO>> update(
            @PathVariable Long id, @Valid @RequestBody SupplierRequestDTO request) {
        return ResponseEntity.ok(ApiResponse.success("Proveedor actualizado", supplierService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Desactivar proveedor (Solo ADMIN)")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        supplierService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Proveedor desactivado exitosamente"));
    }
}
