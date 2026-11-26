package com.plazoleta.usuarios.infrastructure.out.jpa.adapter;

import com.plazoleta.usuarios.domain.model.User;
import com.plazoleta.usuarios.domain.spi.IUserPersistencePort;
import com.plazoleta.usuarios.infrastructure.out.jpa.entity.UserEntity;
import com.plazoleta.usuarios.infrastructure.out.jpa.repository.IUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserJpaAdapter implements IUserPersistencePort {

    private final IUserRepository repository;

    @Override
    public User saveUser(User user) {
        UserEntity entity = UserEntity.builder()
                .id(user.getId())
                .nombre(user.getNombre())
                .apellido(user.getApellido())
                .documentoIdentidad(user.getDocumentoIdentidad())
                .celular(user.getCelular())
                .fechaNacimiento(user.getFechaNacimiento())
                .correo(user.getCorreo())
                .clave(user.getClave())
                .rol(user.getRol())
                .idRestaurante(user.getIdRestaurante())
                .build();
        UserEntity saved = repository.save(entity);
        user.setId(saved.getId());
        return user;
    }

    @Override
    public Optional<User> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<User> findByCorreo(String correo) {
        return repository.findByCorreo(correo).map(this::toDomain);
    }

    @Override
    public boolean existsByCorreo(String correo) {
        return repository.existsByCorreo(correo);
    }

    @Override
    public boolean existsByDocumentoIdentidad(String documento) {
        return repository.existsByDocumentoIdentidad(documento);
    }

    private User toDomain(UserEntity e) {
        return User.builder()
                .id(e.getId())
                .nombre(e.getNombre())
                .apellido(e.getApellido())
                .documentoIdentidad(e.getDocumentoIdentidad())
                .celular(e.getCelular())
                .fechaNacimiento(e.getFechaNacimiento())
                .correo(e.getCorreo())
                .clave(e.getClave())
                .rol(e.getRol())
                .idRestaurante(e.getIdRestaurante())
                .build();
    }
}
