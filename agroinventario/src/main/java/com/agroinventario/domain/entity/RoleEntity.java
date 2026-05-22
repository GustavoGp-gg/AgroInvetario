package com.agroinventario.domain.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entidad que representa un rol de usuario en el sistema.
 * Roles disponibles: ADMIN, ALMACENISTA, CONSULTOR.
 */
@Entity
@Table(name = "roles")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true, length = 30)
    private RoleName nombre;

    @Column(length = 200)
    private String descripcion;

    public enum RoleName {
        ROLE_ADMIN,
        ROLE_ALMACENISTA,
        ROLE_CONSULTOR
    }
}
