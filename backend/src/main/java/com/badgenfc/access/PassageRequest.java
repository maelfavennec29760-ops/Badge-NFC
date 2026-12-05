package com.badgenfc.access;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

// Passage de badge envoyé par une passerelle
public record PassageRequest(
        @NotNull(message = "L'identifiant de l'évenement est obligatoire")
        UUID evenementUuid,
        @NotNull(message = "L'horodatage est obligatoire")
        Instant horodatage,
        @NotBlank(message = "L'UID de la carte est obligatoire")
        @Size(max = 20, message = "UID de carte trop long")
        String uidCarte,
        // Peut être vide : une carte vierge sera refusée (SIGNATURE_INVALIDE), pas rejetée en 400
        @Size(max = 200, message = "Contenu de badge trop long")
        String contenuBadge,
        @NotNull(message = "Le numéro est obligatoire")
        @Positive(message = "Le numéro de porte doit être positif")
        Integer numeroPorte
) {
}
