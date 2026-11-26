package com.plazoleta.usuarios.domain.usecase;

import com.plazoleta.usuarios.domain.exception.DomainException;
import com.plazoleta.usuarios.domain.model.RoleEnum;
import com.plazoleta.usuarios.domain.model.User;
import com.plazoleta.usuarios.domain.spi.IPasswordEncoderPort;
import com.plazoleta.usuarios.domain.spi.IUserPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class UserUseCaseTest {

    private IUserPersistencePort persistencePort;
    private IPasswordEncoderPort passwordEncoderPort;
    private UserUseCase userUseCase;

    @BeforeEach
    void setUp() {
        persistencePort = Mockito.mock(IUserPersistencePort.class);
        passwordEncoderPort = Mockito.mock(IPasswordEncoderPort.class);
        userUseCase = new UserUseCase(persistencePort, passwordEncoderPort);
    }

    @Test
    void createOwner_Success() {
        User owner = User.builder()
                .nombre("Carlos")
                .apellido("Perez")
                .documentoIdentidad("12345678")
                .celular("+573001234567")
                .fechaNacimiento(LocalDate.of(1995, 5, 10))
                .correo("carlos@test.com")
                .clave("1234")
                .build();

        when(passwordEncoderPort.encode("1234")).thenReturn("hashed");
        when(persistencePort.saveUser(any(User.class))).thenAnswer(i -> i.getArgument(0));

        User result = userUseCase.createOwner(owner);
        assertEquals(RoleEnum.PROPIETARIO, result.getRol());
        assertEquals("hashed", result.getClave());
    }

    @Test
    void createOwner_Underage_ThrowsException() {
        User underage = User.builder()
                .nombre("Juan")
                .documentoIdentidad("987654")
                .celular("3001234567")
                .fechaNacimiento(LocalDate.now().minusYears(16))
                .correo("juan@test.com")
                .clave("1234")
                .build();

        assertThrows(DomainException.class, () -> userUseCase.createOwner(underage));
    }
}
