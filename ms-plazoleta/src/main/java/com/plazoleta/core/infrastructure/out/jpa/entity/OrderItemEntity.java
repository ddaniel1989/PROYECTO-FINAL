package com.plazoleta.core.infrastructure.out.jpa.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "pedido_platos")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class OrderItemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long idPlato;
    private String nombrePlato;
    private Integer cantidad;
    private Integer precioUnitario;
}
