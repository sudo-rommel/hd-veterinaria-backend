package com.vethd.backend.DTOs.request;

import jakarta.validation.constraints.Pattern;
import lombok.Builder;

@Builder
public record OwnerRequest(
        String firstName,
        String lastName,
        // Celular peruano: exactamente 9 dígitos y empieza con 9. null = no cambiar el teléfono.
        @Pattern(regexp = "^9\\d{8}$",
                message = "El teléfono debe ser un celular peruano de 9 dígitos que empiece con 9")
        String phone,
        String address,
        String photoUrl
) {
}
