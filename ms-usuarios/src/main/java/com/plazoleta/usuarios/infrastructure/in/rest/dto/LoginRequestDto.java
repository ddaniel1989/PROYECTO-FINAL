package com.plazoleta.usuarios.infrastructure.in.rest.dto;

import lombok.Data;

@Data
public class LoginRequestDto {
    private String correo;
    private String clave;
}
