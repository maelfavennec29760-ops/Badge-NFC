package com.badgenfc.badge;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record EncodageResultatRequest(
        @NotNull UUID badgeUuid,
        boolean reussi,
        @Size(max = 20) String uidCarte,
        @Size(max = 100) String raison
        ) {
    // Validation des deux champss : l'UID n'est obligatoire qu'en cas de réussite
    @AssertTrue(message = "L'UID de la carte est obligatoire quand l'encodage à réussi")
    public boolean isUidPresentSiReussi() {
        return !reussi || (uidCarte != null && !uidCarte.isBlank());
    }
}
