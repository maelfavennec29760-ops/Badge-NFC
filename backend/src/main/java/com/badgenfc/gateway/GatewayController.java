package com.badgenfc.gateway;

import com.badgenfc.access.PassageRequest;
import com.badgenfc.access.PassageResponse;
import com.badgenfc.access.PassageService;
import com.badgenfc.timeclock.PointageRequest;
import com.badgenfc.timeclock.PointageResponse;
import com.badgenfc.timeclock.PointageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Passerelles (machines)", description = "Routes appelées par les passerelle, avec leur clé d'API")
@RestController
@RequestMapping("/api/gateway")
public class GatewayController {
    private final PassageService passageService;
    private final PointageService pointageService;

    public GatewayController(PassageService passageService, PointageService pointageService) {
        this.passageService = passageService;
        this.pointageService = pointageService;
    }

    @Operation(summary = "Vérfier la clé d'API", description = "Permet à une passerelle de vérifier que sa clé est acceptée par le serveur")
    @ApiResponse(responseCode = "200", description = "Clé valide")
    @ApiResponse(responseCode = "401", description = "Clé absente, invalide ou passerelle désactivée")
    @GetMapping("/ping")
    public String ping(@AuthenticationPrincipal Passerelle passerelle) {
        return "Bonjour " + passerelle.getNom() + ", ta clé est valide";
    }

    @Operation(summary = "Envoyer un passage de badge", description = "La passerelle envoie le badge présenté à sa porte. Le serveur décide, enregistre le passage dans le journal et réponse AUTORISE ou REFUSE")
    @ApiResponse(responseCode = "200", description = "Décision prise (autorisé ou refusé)")
    @ApiResponse(responseCode = "400", description = "Requête mal formeé")
    @ApiResponse(responseCode = "401", description = "Clé d'API absente ou invalide")
    @ApiResponse(responseCode = "404", description = "Numéro de porte inconnu")
    @PostMapping("/passages")
    public PassageResponse passage(@Valid @RequestBody PassageRequest requete, @AuthenticationPrincipal Passerelle passerelle) {
        return passageService.enregistrer(requete, passerelle);
    }

    @Operation(summary = "Envoyer un pointage", description = "La pointeuse envoie le badge présenté. Le serveur identifie le salarié, déduit le sens "
                                                            + "(entrée ou sortie) d'après son dernier pointage, ignore les doubles passages rapprochés, "
                                                            + "puis répond AUTORISE avec le sens, ou REFUSE"
    )
    @ApiResponse(responseCode = "200", description = "Pointage traité (badge reconnu avec le sens, ou refusé)")
    @ApiResponse(responseCode = "400", description = "Requête mal formée")
    @ApiResponse(responseCode = "401", description = "Clé d'API absente ou invalide")
    @PostMapping("/pointages")
    public PointageResponse pointage(@Valid @RequestBody PointageRequest requete, @AuthenticationPrincipal Passerelle passerelle) {
        return pointageService.pointer(requete, passerelle);
    }
}
