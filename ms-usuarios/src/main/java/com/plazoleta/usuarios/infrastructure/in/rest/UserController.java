package com.plazoleta.usuarios.infrastructure.in.rest;

import com.plazoleta.usuarios.domain.api.IUserServicePort;
import com.plazoleta.usuarios.domain.model.User;
import com.plazoleta.usuarios.infrastructure.in.rest.dto.UserRequestDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Gestión de Propietarios, Empleados y Clientes")
public class UserController {

    private final IUserServicePort userServicePort;

    @PostMapping("/owner")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Crear cuenta de Propietario (Solo Administrador)")
    public ResponseEntity<User> createOwner(@RequestBody UserRequestDto dto) {
        User created = userServicePort.createOwner(mapToDomain(dto));
        created.setClave(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/employee")
    @PreAuthorize("hasRole('PROPIETARIO')")
    @Operation(summary = "Crear cuenta de Empleado (Solo Propietario)")
    public ResponseEntity<User> createEmployee(@RequestBody UserRequestDto dto) {
        User created = userServicePort.createEmployee(mapToDomain(dto));
        created.setClave(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/client")
    @Operation(summary = "Registrar cuenta de Cliente (Público)")
    public ResponseEntity<User> createClient(@RequestBody UserRequestDto dto) {
        User created = userServicePort.createClient(mapToDomain(dto));
        created.setClave(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar usuario por ID")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        User user = userServicePort.getUserById(id);
        user.setClave(null);
        return ResponseEntity.ok(user);
    }

    private User mapToDomain(UserRequestDto dto) {
        return User.builder()
                .nombre(dto.getNombre())
                .apellido(dto.getApellido())
                .documentoIdentidad(dto.getDocumentoIdentidad())
                .celular(dto.getCelular())
                .fechaNacimiento(dto.getFechaNacimiento())
                .correo(dto.getCorreo())
                .clave(dto.getClave())
                .idRestaurante(dto.getIdRestaurante())
                .build();
    }
}
