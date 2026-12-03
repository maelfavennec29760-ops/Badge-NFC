package com.badgenfc.badge;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BlocageRequest(
        @NotNull(message = "Le motif du blocage est obligatoire")
        MotifBlocage motif
) {
}
