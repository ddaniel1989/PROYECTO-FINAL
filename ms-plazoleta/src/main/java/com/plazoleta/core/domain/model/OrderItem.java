package com.plazoleta.core.domain.model;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {
    private Long idPlato;
    private String nombrePlato;
    private Integer cantidad;
    private Integer precioUnitario;
}
