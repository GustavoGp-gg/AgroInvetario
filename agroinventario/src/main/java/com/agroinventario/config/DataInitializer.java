package com.agroinventario.config;

import com.agroinventario.domain.entity.*;
import com.agroinventario.domain.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Set;

/**
 * Inicializador de datos de ejemplo para el sistema.
 * Crea roles, usuarios, categorías, proveedores y productos iniciales.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (roleRepository.count() > 0) {
            log.info("Datos ya inicializados. Omitiendo carga inicial.");
            return;
        }

        log.info("Iniciando carga de datos de ejemplo para AgroSinú S.A.S...");

        // Roles
        RoleEntity adminRole = roleRepository.save(RoleEntity.builder()
                .nombre(RoleEntity.RoleName.ROLE_ADMIN)
                .descripcion("Acceso total al sistema")
                .build());
        RoleEntity almacenRole = roleRepository.save(RoleEntity.builder()
                .nombre(RoleEntity.RoleName.ROLE_ALMACENISTA)
                .descripcion("Gestión de movimientos de inventario")
                .build());
        RoleEntity consultorRole = roleRepository.save(RoleEntity.builder()
                .nombre(RoleEntity.RoleName.ROLE_CONSULTOR)
                .descripcion("Solo lectura del inventario")
                .build());

        // Usuarios
        userRepository.save(UserEntity.builder()
                .username("admin")
                .password(passwordEncoder.encode("Admin123!"))
                .email("admin@agroinventario.com")
                .nombreCompleto("Administrador del Sistema")
                .roles(Set.of(adminRole))
                .build());

        userRepository.save(UserEntity.builder()
                .username("almacenista")
                .password(passwordEncoder.encode("Almacen123!"))
                .email("almacen@agroinventario.com")
                .nombreCompleto("Juan García - Almacenista")
                .roles(Set.of(almacenRole))
                .build());

        userRepository.save(UserEntity.builder()
                .username("consultor")
                .password(passwordEncoder.encode("Consultor123!"))
                .email("gerente@agroinventario.com")
                .nombreCompleto("Gerente General AgroSinú")
                .roles(Set.of(consultorRole))
                .build());

        // Categorías
        CategoryEntity fertilizantes = categoryRepository.save(CategoryEntity.builder()
                .nombre("Fertilizantes").descripcion("Abonos y nutrientes para cultivos").build());
        CategoryEntity semillas = categoryRepository.save(CategoryEntity.builder()
                .nombre("Semillas Certificadas").descripcion("Semillas de alta calidad para siembra").build());
        CategoryEntity plaguicidas = categoryRepository.save(CategoryEntity.builder()
                .nombre("Plaguicidas").descripcion("Insecticidas, fungicidas y herbicidas").build());
        CategoryEntity concentrados = categoryRepository.save(CategoryEntity.builder()
                .nombre("Concentrados").descripcion("Alimento concentrado para animales").build());
        CategoryEntity equipos = categoryRepository.save(CategoryEntity.builder()
                .nombre("Equipos").descripcion("Herramientas y equipos de labranza").build());

        // Proveedores
        SupplierEntity ferticol = supplierRepository.save(SupplierEntity.builder()
                .nombre("Ferticol S.A.")
                .nit("890-123456-7")
                .telefono("3001234567")
                .email("ventas@ferticol.com")
                .direccion("Carrera 15 # 45-30, Bogotá")
                .build());

        SupplierEntity agropecol = supplierRepository.save(SupplierEntity.builder()
                .nombre("Agropecuaria del Caribe Ltda.")
                .nit("812-345678-9")
                .telefono("3107654321")
                .email("info@agropecol.com.co")
                .direccion("Av. Pedro de Heredia, Cartagena")
                .build());

        // Productos
        productRepository.save(ProductEntity.builder()
                .nombre("Urea 46% (Bulto 50 kg)")
                .descripcion("Fertilizante nitrogenado granulado, alta concentración")
                .precioCosto(new BigDecimal("65000"))
                .precioVenta(new BigDecimal("78000"))
                .stockActual(120).stockMinimo(15)
                .unidadMedida("Bulto").categoria(fertilizantes).proveedor(ferticol).build());

        productRepository.save(ProductEntity.builder()
                .nombre("DAP 18-46-0 (Bulto 50 kg)")
                .descripcion("Fosfato diamónico, fertilizante compuesto")
                .precioCosto(new BigDecimal("95000"))
                .precioVenta(new BigDecimal("115000"))
                .stockActual(8).stockMinimo(10)  // ← STOCK CRÍTICO (para demostrar alertas)
                .unidadMedida("Bulto").categoria(fertilizantes).proveedor(ferticol).build());

        productRepository.save(ProductEntity.builder()
                .nombre("Semilla Maíz Híbrido DK7088 (Bolsa 1 kg)")
                .descripcion("Semilla certificada de maíz amarillo de alta productividad")
                .precioCosto(new BigDecimal("45000"))
                .precioVenta(new BigDecimal("58000"))
                .stockActual(85).stockMinimo(20)
                .unidadMedida("Bolsa").categoria(semillas).proveedor(agropecol).build());

        productRepository.save(ProductEntity.builder()
                .nombre("Semilla de Yuca Señorita")
                .descripcion("Material vegetativo certificado para siembra de yuca")
                .precioCosto(new BigDecimal("2500"))
                .precioVenta(new BigDecimal("3500"))
                .stockActual(5).stockMinimo(50)  // ← STOCK CRÍTICO
                .unidadMedida("Estaca").categoria(semillas).proveedor(agropecol).build());

        productRepository.save(ProductEntity.builder()
                .nombre("Glifosato 480 SL (1 Litro)")
                .descripcion("Herbicida sistémico no selectivo de amplio espectro")
                .precioCosto(new BigDecimal("18000"))
                .precioVenta(new BigDecimal("25000"))
                .stockActual(200).stockMinimo(30)
                .unidadMedida("Litro").categoria(plaguicidas).proveedor(ferticol).build());

        productRepository.save(ProductEntity.builder()
                .nombre("Concentrado Bovino Engorde (Bulto 40 kg)")
                .descripcion("Alimento concentrado para bovinos en etapa de ceba")
                .precioCosto(new BigDecimal("72000"))
                .precioVenta(new BigDecimal("88000"))
                .stockActual(65).stockMinimo(20)
                .unidadMedida("Bulto").categoria(concentrados).proveedor(agropecol).build());

        productRepository.save(ProductEntity.builder()
                .nombre("Fumigadora Manual 20 Litros")
                .descripcion("Fumigadora de mochila manual de acero inoxidable")
                .precioCosto(new BigDecimal("85000"))
                .precioVenta(new BigDecimal("120000"))
                .stockActual(12).stockMinimo(5)
                .unidadMedida("Unidad").categoria(equipos).proveedor(agropecol).build());

        productRepository.save(ProductEntity.builder()
                .nombre("Abono Orgánico Gallinaza (Bulto 50 kg)")
                .descripcion("Abono orgánico natural, rico en nitrógeno y fósforo")
                .precioCosto(new BigDecimal("15000"))
                .precioVenta(new BigDecimal("22000"))
                .stockActual(9).stockMinimo(10)  // ← STOCK CRÍTICO
                .unidadMedida("Bulto").categoria(fertilizantes).proveedor(ferticol).build());

        log.info("Datos iniciales cargados exitosamente: 3 roles, 3 usuarios, 5 categorías, 2 proveedores, 8 productos.");
        log.info("=== CREDENCIALES DE ACCESO ===");
        log.info("ADMIN     -> usuario: admin     | contraseña: Admin123!");
        log.info("ALMACEN   -> usuario: almacenista | contraseña: Almacen123!");
        log.info("CONSULTOR -> usuario: consultor  | contraseña: Consultor123!");
    }
}
