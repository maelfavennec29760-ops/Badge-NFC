package com.badgenfc.timeclock;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public record PointageRequest(
        @NotNull(message = "L'identifiant de l'évenement est obligatoire")
        UUID evenementUuid,
        @NotNull(message = "L'horodatage est obligatoire")
        Instant horodatage,
        @NotBlank(message = "L'UID de la carte est obligatoire")
        @Size(max = 20, message = "UID de carte trop long")
        String uidCarte,
        @Size(max = 200, message = "Contenu de badge trop long")
        String contenuBadge
) {
}
