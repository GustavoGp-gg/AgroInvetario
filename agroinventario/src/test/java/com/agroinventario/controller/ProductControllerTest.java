package com.agroinventario.controller;

import com.agroinventario.api.dto.response.ProductResponseDTO;
import com.agroinventario.domain.service.ProductService;
import com.agroinventario.security.JwtTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de integración para ProductController usando MockMvc.
 * Verifica: autenticación, autorización y respuestas HTTP correctas.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("ProductController - Pruebas de Integración con MockMvc")
class ProductControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean  private ProductService productService;

    private ProductResponseDTO buildProductoDTO() {
        return ProductResponseDTO.builder()
                .id(1L).nombre("Urea 46% (Bulto 50 kg)")
                .precioCosto(new BigDecimal("65000"))
                .precioVenta(new BigDecimal("78000"))
                .stockActual(120).stockMinimo(15)
                .activo(true).stockCritico(false)
                .build();
    }

    // ---- GET /productos ----

    @Test
    @WithMockUser(roles = "CONSULTOR")
    @DisplayName("GET /productos: debe retornar 200 con lista de productos")
    void debeRetornar200ConListaDeProductos() throws Exception {
        when(productService.findAll(null, null)).thenReturn(List.of(buildProductoDTO()));

        mockMvc.perform(get("/productos").contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].nombre").value("Urea 46% (Bulto 50 kg)"))
                .andExpect(jsonPath("$.data[0].stockActual").value(120));
    }

    @Test
    @DisplayName("GET /productos: debe retornar 401 sin token JWT")
    void debeRetornar401SinToken() throws Exception {
        mockMvc.perform(get("/productos"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "CONSULTOR")
    @DisplayName("GET /productos/{id}: debe retornar 200 con producto específico")
    void debeRetornarProductoPorId() throws Exception {
        when(productService.findById(1L)).thenReturn(buildProductoDTO());

        mockMvc.perform(get("/productos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.nombre").value("Urea 46% (Bulto 50 kg)"));
    }

    @Test
    @WithMockUser(roles = "CONSULTOR")
    @DisplayName("GET /productos/alertas: debe retornar 200 con alertas de stock (acceso denegado para CONSULTOR)")
    void debeRetornar403ParaConsultorEnAlertas() throws Exception {
        mockMvc.perform(get("/productos/alertas"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ALMACENISTA")
    @DisplayName("GET /productos/alertas: debe retornar 200 para ALMACENISTA")
    void debeRetornarAlertasParaAlmacenista() throws Exception {
        ProductResponseDTO critico = buildProductoDTO();
        critico.setStockActual(5);
        critico.setStockCritico(true);
        when(productService.findBelowMinimumStock()).thenReturn(List.of(critico));

        mockMvc.perform(get("/productos/alertas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].stockCritico").value(true));
    }

    // ---- POST /productos ----

    @Test
    @WithMockUser(roles = "CONSULTOR")
    @DisplayName("POST /productos: debe retornar 403 para rol CONSULTOR")
    void debeRetornar403AlCrearConRolConsultor() throws Exception {
        String body = """
                {
                    "nombre": "Producto Test",
                    "precioCosto": 10000,
                    "precioVenta": 15000,
                    "stockActual": 50,
                    "categoriaId": 1
                }
                """;
        mockMvc.perform(post("/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("POST /productos: debe retornar 400 con datos inválidos (validación Bean)")
    void debeRetornar400ConDatosInvalidos() throws Exception {
        // Body sin campos obligatorios
        String bodyInvalido = """
                {
                    "nombre": "",
                    "precioCosto": -100
                }
                """;
        mockMvc.perform(post("/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("VALIDATION_ERROR"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("POST /productos: debe retornar 201 con datos válidos")
    void debeRetornar201AlCrearProductoValido() throws Exception {
        when(productService.create(any())).thenReturn(buildProductoDTO());

        String bodyValido = """
                {
                    "nombre": "Urea 46% (Bulto 50 kg)",
                    "descripcion": "Fertilizante nitrogenado",
                    "precioCosto": 65000,
                    "precioVenta": 78000,
                    "stockActual": 100,
                    "stockMinimo": 15,
                    "unidadMedida": "Bulto",
                    "categoriaId": 1
                }
                """;

        mockMvc.perform(post("/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyValido))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.data.id").value(1));
    }

    // ---- DELETE /productos ----

    @Test
    @WithMockUser(roles = "ALMACENISTA")
    @DisplayName("DELETE /productos/{id}: debe retornar 403 para ALMACENISTA")
    void debeRetornar403AlEliminarConRolAlmacenista() throws Exception {
        mockMvc.perform(delete("/productos/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("DELETE /productos/{id}: debe retornar 200 para ADMIN")
    void debeRetornar200AlEliminarConRolAdmin() throws Exception {
        mockMvc.perform(delete("/productos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }
}
