package com.agroinventario;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Clase principal de la aplicación AgroInventario API REST.
 * Sistema de Gestión de Inventario para AgroSinú S.A.S. - Cereté, Córdoba.
 *
 * @author Grupo CIPA - Universidad de Cartagena
 * @version 1.0.0
 */
@SpringBootApplication
@EnableJpaAuditing
public class AgroInventarioApplication {

    public static void main(String[] args) {
        SpringApplication.run(AgroInventarioApplication.class, args);
    }
}
