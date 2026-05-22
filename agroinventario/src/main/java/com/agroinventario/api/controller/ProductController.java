package com.agroinventario.api.controller;

import com.agroinventario.api.dto.request.ProductRequestDTO;
import com.agroinventario.api.dto.response.ApiResponse;
import com.agroinventario.api.dto.response.ProductResponseDTO;
import com.agroinventario.domain.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para la gestión de productos del inventario.
 * Aplica SRP: solo gestiona las peticiones HTTP de productos.
 * Aplica DIP: depende de la interfaz ProductService, no de la implementación.
 */
@RestController
@RequestMapping("/productos")
@RequiredArgsConstructor
@Tag(name = "Productos", description = "Gestión del catálogo de productos del inventario de AgroSinú S.A.S.")
@SecurityRequirement(name = "bearerAuth")
public class ProductController {

    // Inyección por constructor (DIP + código limpio)
    private final ProductService productService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','ALMACENISTA','CONSULTOR')")
    @Operation(
        summary = "Listar productos",
        description = "Retorna todos los productos activos. Permite filtrar por nombre y/o categoría."
    )
    public ResponseEntity<ApiResponse<List<ProductResponseDTO>>> getAll(
            @Parameter(description = "Filtrar por nombre (búsqueda parcial)")
            @RequestParam(required = false) String nombre,
            @Parameter(description = "Filtrar por ID de categoría")
            @RequestParam(required = false) Long categoriaId) {

        List<ProductResponseDTO> productos = productService.findAll(nombre, categoriaId);
        return ResponseEntity.ok(ApiResponse.success(
                "Se encontraron " + productos.size() + " productos", productos));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ALMACENISTA','CONSULTOR')")
    @Operation(summary = "Obtener producto por ID")
    public ResponseEntity<ApiResponse<ProductResponseDTO>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Producto encontrado", productService.findById(id)));
    }

    @GetMapping("/alertas")
    @PreAuthorize("hasAnyRole('ADMIN','ALMACENISTA')")
    @Operation(
        summary = "Alertas de stock mínimo",
        description = "Retorna productos cuyo stock actual es igual o inferior al stock mínimo configurado (RN-06)"
    )
    public ResponseEntity<ApiResponse<List<ProductResponseDTO>>> getStockAlerts() {
        List<ProductResponseDTO> alertas = productService.findBelowMinimumStock();
        String mensaje = alertas.isEmpty()
                ? "No hay productos con stock crítico"
                : "¡ATENCIÓN! " + alertas.size() + " producto(s) con stock crítico";
        return ResponseEntity.ok(ApiResponse.success(mensaje, alertas));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear producto (Solo ADMIN)", description = "Crea un nuevo producto en el catálogo. RN-02: precioVenta >= precioCosto.")
    public ResponseEntity<ApiResponse<ProductResponseDTO>> create(
            @Valid @RequestBody ProductRequestDTO request) {
        ProductResponseDTO created = productService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Producto creado exitosamente", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar producto (Solo ADMIN)")
    public ResponseEntity<ApiResponse<ProductResponseDTO>> update(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequestDTO request) {
        return ResponseEntity.ok(ApiResponse.success("Producto actualizado exitosamente",
                productService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Desactivar producto (Solo ADMIN)",
        description = "Marca el producto como inactivo (RN-08). No elimina el registro para preservar el historial."
    )
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Producto desactivado exitosamente"));
    }
}
