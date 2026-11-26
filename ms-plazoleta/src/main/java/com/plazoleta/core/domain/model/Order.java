package com.plazoleta.core.domain.model;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    private Long id;
    private Long idCliente;
    private String correoCliente;
    private String celularCliente;
    private LocalDateTime fecha;
    private OrderStatus estado;
    private Long idChef;
    private Long idRestaurante;
    private String pinSeguridad;
    private List<OrderItem> platos;
}
