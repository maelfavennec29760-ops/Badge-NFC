package com.badgenfc.gateway;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Passerelles (machines)", description = "Routes appelées par les passerelle, avec leur clé d'API")
@RestController
@RequestMapping("/api/gateway")
public class GatewayController {

    @Operation(summary = "Vérfier la clé d'API", description = "Permet à une passerelle de vérifier que sa clé est acceptée par le serveur")
    @ApiResponse(responseCode = "200", description = "Clé valide")
    @ApiResponse(responseCode = "401", description = "Clé absente, invalide ou passerelle désactivée")
    @GetMapping("/ping")
    public String ping(@AuthenticationPrincipal Passerelle passerelle) {
        return "Bonjour " + passerelle.getNom() + ", ta clé est valide";
    }

}
