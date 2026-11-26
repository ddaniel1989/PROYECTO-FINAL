package com.plazoleta.usuarios.domain.usecase;

import com.plazoleta.usuarios.domain.api.IUserServicePort;
import com.plazoleta.usuarios.domain.exception.DomainException;
import com.plazoleta.usuarios.domain.model.RoleEnum;
import com.plazoleta.usuarios.domain.model.User;
import com.plazoleta.usuarios.domain.spi.IPasswordEncoderPort;
import com.plazoleta.usuarios.domain.spi.IUserPersistencePort;
import java.time.LocalDate;
import java.time.Period;
import java.util.regex.Pattern;

public class UserUseCase implements IUserServicePort {

    private final IUserPersistencePort persistencePort;
    private final IPasswordEncoderPort passwordEncoderPort;

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?\\d{1,12}$");
    private static final Pattern DOC_PATTERN = Pattern.compile("^\\d+$");

    public UserUseCase(IUserPersistencePort persistencePort, IPasswordEncoderPort passwordEncoderPort) {
        this.persistencePort = persistencePort;
        this.passwordEncoderPort = passwordEncoderPort;
    }

    @Override
    public User createOwner(User user) {
        validateCommonFields(user);
        validateAdult(user.getFechaNacimiento());
        user.setRol(RoleEnum.PROPIETARIO);
        user.setClave(passwordEncoderPort.encode(user.getClave()));
        return persistencePort.saveUser(user);
    }

    @Override
    public User createEmployee(User user) {
        validateCommonFields(user);
        if (user.getIdRestaurante() == null) {
            throw new DomainException("El empleado debe estar asociado a un restaurante.");
        }
        user.setRol(RoleEnum.EMPLEADO);
        user.setClave(passwordEncoderPort.encode(user.getClave()));
        return persistencePort.saveUser(user);
    }

    @Override
    public User createClient(User user) {
        validateCommonFields(user);
        user.setRol(RoleEnum.CLIENTE);
        user.setClave(passwordEncoderPort.encode(user.getClave()));
        return persistencePort.saveUser(user);
    }

    @Override
    public User getUserById(Long id) {
        return persistencePort.findById(id)
                .orElseThrow(() -> new DomainException("Usuario no encontrado con ID: " + id));
    }

    @Override
    public User getUserByEmail(String email) {
        return persistencePort.findByCorreo(email)
                .orElseThrow(() -> new DomainException("Usuario no encontrado con correo: " + email));
    }

    private void validateCommonFields(User user) {
        if (user.getCorreo() == null || !EMAIL_PATTERN.matcher(user.getCorreo()).matches()) {
            throw new DomainException("Formato de correo electrónico inválido.");
        }
        if (user.getCelular() == null || !PHONE_PATTERN.matcher(user.getCelular()).matches() || user.getCelular().length() > 13) {
            throw new DomainException("El celular debe ser numérico, máximo 13 caracteres y puede iniciar con '+'.");
        }
        if (user.getDocumentoIdentidad() == null || !DOC_PATTERN.matcher(user.getDocumentoIdentidad()).matches()) {
            throw new DomainException("El documento de identidad debe ser únicamente numérico.");
        }
        if (persistencePort.existsByCorreo(user.getCorreo())) {
            throw new DomainException("Ya existe un usuario registrado con ese correo.");
        }
        if (persistencePort.existsByDocumentoIdentidad(user.getDocumentoIdentidad())) {
            throw new DomainException("Ya existe un usuario registrado con ese documento.");
        }
    }

    private void validateAdult(LocalDate birthDate) {
        if (birthDate == null || Period.between(birthDate, LocalDate.now()).getYears() < 18) {
            throw new DomainException("El propietario debe ser mayor de edad (18 años o más).");
        }
    }
}
