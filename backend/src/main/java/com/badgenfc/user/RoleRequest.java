package com.badgenfc.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record RoleRequest(
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
        String nom,
        boolean accesDimanche,
        @NotNull(message = "Le groupe est obligatoire")
        Long groupeId,
        @NotNull(message = "La liste des zones est obligatoire")
        Set<Long> zoneIds
) {

}
