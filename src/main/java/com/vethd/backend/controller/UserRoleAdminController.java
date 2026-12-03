package com.vethd.backend.controller;

import com.vethd.backend.DTOs.request.UserRoleRequest;
import com.vethd.backend.DTOs.response.UserRoleResponse;
import com.vethd.backend.model.Role;
import com.vethd.backend.model.User;
import com.vethd.backend.services.UserRoleService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/usuarios")
@RequiredArgsConstructor
public class UserRoleAdminController {

    private final UserRoleService userRoleService;

    public record AdminUserSummaryResponse(
            UUID id,
            String dni,
            String firstName,
            String lastName,
            String email,
            boolean active,
            UUID roleId,
            String roleName
    ) {}

    public record AdminCreateUserRequest(
            @NotBlank(message = "El DNI es obligatorio") String dni,
            @NotBlank(message = "El nombre es obligatorio") String firstName,
            @NotBlank(message = "El apellido es obligatorio") String lastName,
            @NotBlank(message = "El correo es obligatorio") @Email(message = "Correo inválido") String email,
            @NotBlank(message = "La contraseña es obligatoria") @Size(min = 6, message = "Mínimo 6 caracteres") String password,
            @NotNull(message = "El rol es obligatorio") UUID roleId
    ) {}

    @GetMapping
    public ResponseEntity<List<AdminUserSummaryResponse>> listUsers() {
        List<AdminUserSummaryResponse> users = userRoleService.listAllUsers().stream()
                .map(u -> new AdminUserSummaryResponse(
                        u.getId(),
                        u.getDni(),
                        u.getFirstName(),
                        u.getLastName(),
                        u.getEmail(),
                        u.isActive(),
                        u.getRole() != null ? u.getRole().getId() : null,
                        u.getRole() != null ? u.getRole().getName() : null
                ))
                .toList();
        return ResponseEntity.ok(users);
    }

    @PostMapping
    public ResponseEntity<AdminUserSummaryResponse> createUser(
            @Valid @RequestBody AdminCreateUserRequest request
    ) {
        User u = userRoleService.createUser(
                request.dni(),
                request.firstName(),
                request.lastName(),
                request.email(),
                request.password(),
                request.roleId()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(new AdminUserSummaryResponse(
                u.getId(),
                u.getDni(),
                u.getFirstName(),
                u.getLastName(),
                u.getEmail(),
                u.isActive(),
                u.getRole().getId(),
                u.getRole().getName()
        ));
    }

    // Asignar o cambiar rol de un usuario
    @PatchMapping("/{id}/rol")
    public ResponseEntity<UserRoleResponse> assignRole(
            @PathVariable UUID id,
            @Valid @RequestBody UserRoleRequest request
    ) {

        User user = userRoleService.assignRole(
                id,
                request.roleId()
        );

        Role role = user.getRole();

        UserRoleResponse response = new UserRoleResponse(
                user.getId(),
                user.getEmail(),
                role.getId(),
                role.getName()
        );

        return ResponseEntity.ok(response);
    }
}
