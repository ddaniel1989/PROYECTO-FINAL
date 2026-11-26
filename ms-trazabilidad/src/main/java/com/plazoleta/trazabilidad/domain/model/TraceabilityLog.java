package com.plazoleta.trazabilidad.domain.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "trazabilidad_pedidos")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TraceabilityLog {
    @Id
    private String id;
    private Long idPedido;
    private Long idCliente;
    private String correoCliente;
    private Long idRestaurante;
    private Long idEmpleado;
    private LocalDateTime fecha;
    private String estadoAnterior;
    private String estadoNuevo;
}
