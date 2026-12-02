package com.badgenfc.door;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PorteRequest(
        @NotNull(message = "Le numéro est obligatoire")
        @Positive(message = "Le numéro doit être supérieur à 0")
        Integer numero,
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
        String nom,
        @NotBlank(message = "L'identifiant du SVG est obligatoire")
        @Size(max = 50, message = "L'identifiant SVG ne doit pas dépasser 50 caractères")
        String svgId,
        @NotNull(message = "Zone est obligatoire")
        Long zoneId
) {
}
