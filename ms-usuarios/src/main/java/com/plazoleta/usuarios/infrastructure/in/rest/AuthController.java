package com.plazoleta.usuarios.infrastructure.in.rest;

import com.plazoleta.usuarios.domain.api.IUserServicePort;
import com.plazoleta.usuarios.domain.exception.DomainException;
import com.plazoleta.usuarios.domain.model.User;
import com.plazoleta.usuarios.domain.spi.IPasswordEncoderPort;
import com.plazoleta.usuarios.infrastructure.in.rest.dto.LoginRequestDto;
import com.plazoleta.usuarios.infrastructure.security.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Endpoints para inicio de sesión y generación de JWT")
public class AuthController {

    private final IUserServicePort userServicePort;
    private final IPasswordEncoderPort passwordEncoderPort;
    private final JwtService jwtService;

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión con correo y contraseña")
    public ResponseEntity<?> login(@RequestBody LoginRequestDto request) {
        User user = userServicePort.getUserByEmail(request.getCorreo());
        if (!passwordEncoderPort.matches(request.getClave(), user.getClave())) {
            throw new DomainException("Credenciales incorrectas.");
        }
        String token = jwtService.generateToken(user);
        return ResponseEntity.ok(Map.of(
                "token", token,
                "id", user.getId(),
                "nombre", user.getNombre(),
                "correo", user.getCorreo(),
                "rol", user.getRol().name(),
                "idRestaurante", user.getIdRestaurante() != null ? user.getIdRestaurante() : 0
        ));
    }
}
