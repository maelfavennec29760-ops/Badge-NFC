package com.badgenfc.gateway;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PasserelleRequest(
        @NotBlank @Size(max = 100) String nom
) {
}
