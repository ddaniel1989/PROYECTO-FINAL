package com.plazoleta.usuarios.infrastructure.configuration;

import com.plazoleta.usuarios.domain.api.IUserServicePort;
import com.plazoleta.usuarios.domain.model.RoleEnum;
import com.plazoleta.usuarios.domain.model.User;
import com.plazoleta.usuarios.domain.spi.IPasswordEncoderPort;
import com.plazoleta.usuarios.domain.spi.IUserPersistencePort;
import com.plazoleta.usuarios.domain.usecase.UserUseCase;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;

@Configuration
public class BeanConfiguration {

    @Bean
    public IUserServicePort userServicePort(IUserPersistencePort persistencePort, IPasswordEncoderPort encoderPort) {
        return new UserUseCase(persistencePort, encoderPort);
    }

    // Crea un usuario ADMINISTRADOR por defecto al arrancar si no existe
    @Bean
    public CommandLineRunner initAdmin(IUserPersistencePort persistencePort, IPasswordEncoderPort encoderPort) {
        return args -> {
            if (!persistencePort.existsByCorreo("admin@plazoleta.com")) {
                persistencePort.saveUser(User.builder()
                        .nombre("Super")
                        .apellido("Admin")
                        .documentoIdentidad("1000000001")
                        .celular("+573000000000")
                        .fechaNacimiento(LocalDate.of(1990, 1, 1))
                        .correo("admin@plazoleta.com")
                        .clave(encoderPort.encode("admin123"))
                        .rol(RoleEnum.ADMINISTRADOR)
                        .build());
            }
        };
    }
}
