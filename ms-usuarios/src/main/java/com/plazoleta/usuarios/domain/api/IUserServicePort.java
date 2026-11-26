package com.plazoleta.usuarios.domain.api;

import com.plazoleta.usuarios.domain.model.User;

public interface IUserServicePort {
    User createOwner(User user);
    User createEmployee(User user);
    User createClient(User user);
    User getUserById(Long id);
    User getUserByEmail(String email);
}
