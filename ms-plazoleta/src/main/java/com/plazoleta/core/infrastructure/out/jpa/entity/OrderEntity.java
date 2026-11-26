package com.plazoleta.core.infrastructure.out.jpa.entity;

import com.plazoleta.core.domain.model.OrderStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "pedidos")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class OrderEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long idCliente;
    private String correoCliente;
    private String celularCliente;
    private LocalDateTime fecha;
    @Enumerated(EnumType.STRING)
    private OrderStatus estado;
    private Long idChef;
    private Long idRestaurante;
    private String pinSeguridad;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "id_pedido")
    private List<OrderItemEntity> platos;
}
