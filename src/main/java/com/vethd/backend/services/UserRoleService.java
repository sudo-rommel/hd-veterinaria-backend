package com.vethd.backend.services;

import com.vethd.backend.model.User;

import java.util.List;
import java.util.UUID;

public interface UserRoleService {

    // Listar todos los usuarios con su rol
    List<User> listAllUsers();

    // Crear un usuario asignandole un rol
    User createUser(String dni, String firstName, String lastName, String email, String password, UUID roleId);

    // Asignar un rol existente a un usuario
    User assignRole(UUID userId, UUID roleId);
}
