package com.badgenfc.badge;

import jakarta.validation.constraints.NotNull;

public record EncodageRequest(
        @NotNull Long utilisateurId,
        @NotNull Long passerelleId
) {
}
