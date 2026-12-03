package com.badgenfc.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UtilisateurRequest(
        @NotBlank(message = "Le matricule est obligatoire")
        @Size (max = 50, message = "Le matricule ne doit pas dépasser 50 caractères")
        String matricule,
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
        String nom,
        @NotBlank(message = "Le prénom est obligatoire")
        @Size(max =100, message = "Le prénom ne doit pas dépasser 100 caractères")
        String prenom,
        @Size(max = 100, message = "Le service ne doit pas dépasser 100 caractères")
        String service,
        @NotNull(message = "Le rôle est obligatoire")
        Long roleId
) {
}
