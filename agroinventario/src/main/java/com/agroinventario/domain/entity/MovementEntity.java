package com.agroinventario.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Entidad que representa un movimiento de inventario (entrada o salida).
 * Los movimientos son inmutables: no pueden ser eliminados ni modificados
 * (Regla de Negocio RN-07).
 */
@Entity
@Table(name = "movimientos_inventario",
    indexes = {
        @Index(name = "idx_movimiento_producto", columnList = "producto_id"),
        @Index(name = "idx_movimiento_fecha", columnList = "fecha_hora"),
        @Index(name = "idx_movimiento_tipo", columnList = "tipo")
    }
)
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(exclude = {"producto", "usuario"})
@ToString(exclude = {"producto", "usuario"})
public class MovementEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private MovementType tipo;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(length = 500)
    private String observaciones;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private ProductEntity producto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private UserEntity usuario;

    @CreatedDate
    @Column(name = "fecha_registro", updatable = false)
    private LocalDateTime fechaRegistro;

    public enum MovementType {
        ENTRADA,
        SALIDA
    }
}
