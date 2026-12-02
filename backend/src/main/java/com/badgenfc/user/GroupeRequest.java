package com.badgenfc.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GroupeRequest(
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
        String nom
) {
}
