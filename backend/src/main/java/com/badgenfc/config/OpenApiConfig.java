package com.badgenfc.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Badge NFC - API",
                version = "v1",
                description = "Contrôle d'accès et pointeuse par badge NFC"
        ),
        // Par défaut, toutes les routes demandent le token
        security = @SecurityRequirement(name = "bearerAuth")
)

// Décris comment on s'authentifie : un JWT dans l'en-tête Authorization
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class OpenApiConfig {
}
