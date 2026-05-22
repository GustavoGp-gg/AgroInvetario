package com.agroinventario.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de la documentación OpenAPI 3.0 con Swagger UI.
 * Disponible en: /swagger-ui.html
 */
@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "AgroInventario API REST",
        version = "1.0.0",
        description = "Sistema de Gestión de Inventario para AgroSinú S.A.S. - Cereté, Córdoba. " +
                      "Desarrollado con Spring Boot 3 y PostgreSQL. " +
                      "Proyecto Colaborativo - Ingeniería de Software - Universidad de Cartagena.",
        contact = @Contact(
            name = "Grupo CIPA - Universidad de Cartagena",
            email = "grupo.cipa@udc.edu.co"
        ),
        license = @License(name = "MIT", url = "https://opensource.org/licenses/MIT")
    ),
    servers = {
        @Server(url = "/api/v1", description = "Servidor Local"),
        @Server(url = "http://localhost:8080/api/v1", description = "Servidor de Desarrollo")
    }
)
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT",
    in = SecuritySchemeIn.HEADER,
    description = "Token JWT obtenido del endpoint POST /auth/login"
)
public class SwaggerConfig {
}
