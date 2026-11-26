package com.plazoleta.usuarios.infrastructure.out.jpa.entity;

import com.plazoleta.usuarios.domain.model.RoleEnum;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "usuarios")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nombre;
    private String apellido;
    @Column(unique = true, nullable = false)
    private String documentoIdentidad;
    private String celular;
    private LocalDate fechaNacimiento;
    @Column(unique = true, nullable = false)
    private String correo;
    @Column(nullable = false)
    private String clave;
    @Enumerated(EnumType.STRING)
    private RoleEnum rol;
    private Long idRestaurante;
}
