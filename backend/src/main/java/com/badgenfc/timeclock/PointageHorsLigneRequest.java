package com.badgenfc.timeclock;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

// Pointage fait pendant une panne : le serveur calcule le sens à la reception
public record PointageHorsLigneRequest(
        @NotNull UUID evenementUuid,
        @NotNull Instant horodatage,
        @NotNull UUID badgeUuid
) {
}
