package com.badgenfc.access;

import java.time.Instant;
import java.util.UUID;

public record PassageEvenement(
        UUID evenementUuid,
        Instant horodatage,
        String salarie,
        String porte,
        ResultatAcces resultat,
        String motif
) {
}
