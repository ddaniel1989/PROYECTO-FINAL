package com.plazoleta.usuarios.domain.spi;

import com.plazoleta.usuarios.domain.model.User;
import java.util.Optional;

public interface IUserPersistencePort {
    User saveUser(User user);
    Optional<User> findById(Long id);
    Optional<User> findByCorreo(String correo);
    boolean existsByCorreo(String correo);
    boolean existsByDocumentoIdentidad(String documento);
}
