package com.vethd.backend.services.impl;

import com.vethd.backend.model.Owner;
import com.vethd.backend.model.Role;
import com.vethd.backend.model.User;
import com.vethd.backend.model.Veterinarian;
import com.vethd.backend.repository.OwnerRepository;
import com.vethd.backend.repository.RoleRepository;
import com.vethd.backend.repository.UserRepository;
import com.vethd.backend.repository.VeterinarianRepository;
import com.vethd.backend.services.UserRoleService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserRoleServiceImpl implements UserRoleService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final VeterinarianRepository veterinarianRepository;
    private final OwnerRepository ownerRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public List<User> listAllUsers() {
        return userRepository.findAll();
    }

    @Override
    @Transactional
    public User createUser(String dni, String firstName, String lastName, String email, String password, UUID roleId) {
        String normalizedEmail = email.trim().toLowerCase();
        String normalizedDni = dni.trim();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo electrónico ya está registrado");
        }
        if (userRepository.existsByDni(normalizedDni)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El DNI ya está registrado");
        }

        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El rol no existe"));

        User user = User.builder()
                .dni(normalizedDni)
                .firstName(firstName.trim())
                .lastName(lastName.trim())
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(password))
                .role(role)
                .active(true)
                .build();

        User saved = userRepository.save(user);
        ensureRoleProfile(saved, role.getName());
        return saved;
    }

    @Override
    @Transactional
    public User assignRole(UUID userId, UUID roleId) {

        if (userId == null || roleId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El usuario y el rol son obligatorios"
            );
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "El usuario no existe"
                        )
                );

        Role role = roleRepository.findById(roleId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "El rol no existe"
                        )
                );

        // Evitar guardar si el usuario ya tiene el rol
        if (user.getRole() != null &&
                user.getRole().getId().equals(roleId)) {
            return user;
        }

        // Actualizar la relacion entre usuario y rol
        user.setRole(role);

        User saved = userRepository.save(user);
        ensureRoleProfile(saved, role.getName());
        return saved;
    }

    private void ensureRoleProfile(User user, String roleName) {
        String upper = roleName.toUpperCase();
        if (upper.contains("VETERINARIO") && veterinarianRepository.findByUserId(user.getId()).isEmpty()) {
            veterinarianRepository.save(Veterinarian.builder().user(user).active(true).build());
        } else if ((upper.contains("PROPIETARIO") || upper.contains("OWNER")) && ownerRepository.findByUserId(user.getId()).isEmpty()) {
            ownerRepository.save(Owner.builder().user(user).build());
        }
    }
}
