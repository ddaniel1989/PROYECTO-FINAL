package com.plazoleta.usuarios.infrastructure.in.rest.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class UserRequestDto {
    private String nombre;
    private String apellido;
    private String documentoIdentidad;
    private String celular;
    private LocalDate fechaNacimiento;
    private String correo;
    private String clave;
    private Long idRestaurante;
}
