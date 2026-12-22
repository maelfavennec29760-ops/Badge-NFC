package com.badgenfc.badge;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record EncodageHorsLigneRequest(
        @NotNull UUID badgeUuid,
        @NotNull UUID ancienBadgeUuid,
        @NotBlank @Size(max = 20) String uidCarte
) {
}
