package com.badgenfc.access;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public record PassageHorsLigneRequest(
        @NotNull UUID evenementUuid,
        @NotNull Instant horodatage,
        @NotBlank @Size(max = 20) String uidCarte,
        UUID badgeUuid, // null si la carte n'est pas un de nos badges
        @NotNull @Positive Integer numeroPorte,
        @NotNull ResultatAcces resultat,
        MotifRefus motif // null si autorisé
        ) {
}
