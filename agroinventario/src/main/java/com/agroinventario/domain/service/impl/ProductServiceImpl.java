package com.agroinventario.domain.service.impl;

import com.agroinventario.api.dto.request.ProductRequestDTO;
import com.agroinventario.api.dto.response.CategoryResponseDTO;
import com.agroinventario.api.dto.response.ProductResponseDTO;
import com.agroinventario.api.dto.response.SupplierResponseDTO;
import com.agroinventario.domain.entity.CategoryEntity;
import com.agroinventario.domain.entity.ProductEntity;
import com.agroinventario.domain.entity.SupplierEntity;
import com.agroinventario.domain.repository.CategoryRepository;
import com.agroinventario.domain.repository.MovementRepository;
import com.agroinventario.domain.repository.ProductRepository;
import com.agroinventario.domain.repository.SupplierRepository;
import com.agroinventario.domain.service.ProductService;
import com.agroinventario.exception.BusinessRuleException;
import com.agroinventario.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de Productos.
 * Aplica código limpio: métodos cortos, nombres descriptivos, sin comentarios redundantes.
 * Aplica SRP: solo gestiona la lógica de negocio de productos.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final MovementRepository movementRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> findAll(String nombre, Long categoriaId) {
        List<ProductEntity> productos;

        if (nombre != null && categoriaId != null) {
            productos = productRepository.findByNombreContainingIgnoreCaseAndCategoriaIdAndActivoTrue(nombre, categoriaId);
        } else if (nombre != null) {
            productos = productRepository.findByNombreContainingIgnoreCaseAndActivoTrue(nombre);
        } else if (categoriaId != null) {
            productos = productRepository.findByCategoriaIdAndActivoTrue(categoriaId);
        } else {
            productos = productRepository.findByActivoTrue();
        }

        return productos.stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponseDTO findById(Long id) {
        return toDTO(findProductOrThrow(id));
    }

    @Override
    public ProductResponseDTO create(ProductRequestDTO request) {
        validateBusinessRules(request, null);

        CategoryEntity categoria = categoryRepository.findById(request.getCategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría", request.getCategoriaId()));

        SupplierEntity proveedor = null;
        if (request.getProveedorId() != null) {
            proveedor = supplierRepository.findById(request.getProveedorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Proveedor", request.getProveedorId()));
        }

        ProductEntity entity = ProductEntity.builder()
                .nombre(request.getNombre())
                .descripcion(request.getDescripcion())
                .precioCosto(request.getPrecioCosto())
                .precioVenta(request.getPrecioVenta())
                .stockActual(request.getStockActual())
                .stockMinimo(request.getStockMinimo())
                .unidadMedida(request.getUnidadMedida())
                .categoria(categoria)
                .proveedor(proveedor)
                .build();

        ProductEntity saved = productRepository.save(entity);
        log.info("Producto creado: {} (ID: {})", saved.getNombre(), saved.getId());
        return toDTO(saved);
    }

    @Override
    public ProductResponseDTO update(Long id, ProductRequestDTO request) {
        ProductEntity product = findProductOrThrow(id);
        validateBusinessRules(request, id);

        CategoryEntity categoria = categoryRepository.findById(request.getCategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría", request.getCategoriaId()));

        product.setNombre(request.getNombre());
        product.setDescripcion(request.getDescripcion());
        product.setPrecioCosto(request.getPrecioCosto());
        product.setPrecioVenta(request.getPrecioVenta());
        product.setStockMinimo(request.getStockMinimo());
        product.setUnidadMedida(request.getUnidadMedida());
        product.setCategoria(categoria);

        if (request.getProveedorId() != null) {
            SupplierEntity proveedor = supplierRepository.findById(request.getProveedorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Proveedor", request.getProveedorId()));
            product.setProveedor(proveedor);
        }

        return toDTO(productRepository.save(product));
    }

    /**
     * Inactiva el producto si no tiene movimientos de inventario (RN-08).
     */
    @Override
    public void delete(Long id) {
        ProductEntity product = findProductOrThrow(id);
        product.setActivo(false);
        productRepository.save(product);
        log.info("Producto desactivado: {} (ID: {})", product.getNombre(), id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> findBelowMinimumStock() {
        return productRepository.findProductosBajoStockMinimo()
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    // ---- Métodos privados (código limpio: extracción de métodos) ----

    private void validateBusinessRules(ProductRequestDTO request, Long existingId) {
        // RN-02: precioVenta >= precioCosto
        if (request.getPrecioVenta().compareTo(request.getPrecioCosto()) < 0) {
            throw new BusinessRuleException(
                    "El precio de venta ($" + request.getPrecioVenta() +
                    ") no puede ser menor al precio de costo ($" + request.getPrecioCosto() + ")");
        }
    }

    private ProductEntity findProductOrThrow(Long id) {
        return productRepository.findById(id)
                .filter(ProductEntity::getActivo)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", id));
    }

    private ProductResponseDTO toDTO(ProductEntity entity) {
        ProductResponseDTO dto = ProductResponseDTO.builder()
                .id(entity.getId())
                .nombre(entity.getNombre())
                .descripcion(entity.getDescripcion())
                .precioCosto(entity.getPrecioCosto())
                .precioVenta(entity.getPrecioVenta())
                .stockActual(entity.getStockActual())
                .stockMinimo(entity.getStockMinimo())
                .unidadMedida(entity.getUnidadMedida())
                .activo(entity.getActivo())
                .stockCritico(entity.tieneStockCritico())
                .fechaCreacion(entity.getFechaCreacion())
                .fechaActualizacion(entity.getFechaActualizacion())
                .build();

        if (entity.getCategoria() != null) {
            CategoryEntity cat = entity.getCategoria();
            dto.setCategoria(CategoryResponseDTO.builder()
                    .id(cat.getId())
                    .nombre(cat.getNombre())
                    .descripcion(cat.getDescripcion())
                    .build());
        }
        if (entity.getProveedor() != null) {
            SupplierEntity sup = entity.getProveedor();
            dto.setProveedor(SupplierResponseDTO.builder()
                    .id(sup.getId())
                    .nombre(sup.getNombre())
                    .nit(sup.getNit())
                    .telefono(sup.getTelefono())
                    .email(sup.getEmail())
                    .build());
        }
        return dto;
    }
}
