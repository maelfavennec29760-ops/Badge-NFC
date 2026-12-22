package com.badgenfc.gateway;

import com.badgenfc.access.PassageHorsLigneRequest;
import com.badgenfc.access.PassageRequest;
import com.badgenfc.access.PassageResponse;
import com.badgenfc.access.PassageService;
import com.badgenfc.badge.EncodageHorsLigneRequest;
import com.badgenfc.badge.EncodageResultatRequest;
import com.badgenfc.badge.EncodageService;
import com.badgenfc.timeclock.PointageHorsLigneRequest;
import com.badgenfc.timeclock.PointageRequest;
import com.badgenfc.timeclock.PointageResponse;
import com.badgenfc.timeclock.PointageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Tag(name = "Passerelles (machines)", description = "Routes appelées par les passerelle, avec leur clé d'API")
@RestController
@RequestMapping("/api/gateway")
public class GatewayController {
    private final PassageService passageService;
    private final PointageService pointageService;
    private final FluxPasserelleService fluxPasserelleService;
    private final EncodageService encodageService;
    private final ExportDroitsService exportDroitsService;

    public GatewayController(PassageService passageService, PointageService pointageService, FluxPasserelleService fluxPasserelleService, EncodageService encodageService, ExportDroitsService exportDroitsService) {
        this.passageService = passageService;
        this.pointageService = pointageService;
        this.fluxPasserelleService = fluxPasserelleService;
        this.encodageService = encodageService;
        this.exportDroitsService = exportDroitsService;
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

    @Operation(summary = "S'abonner aux demandes du serveur", description = "Flux SSE : la passerelle reste connectée et reçoit les demandes d'encodage")
    @ApiResponse(responseCode = "200", description = "Flux ouvert")
    @ApiResponse(responseCode = "401", description = "Clé d'API absente ou invalide")
    @GetMapping(value = "/flux", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter flux(@AuthenticationPrincipal Passerelle passerelle) {
        return fluxPasserelleService.abonner(passerelle.getId());
    }

    @Operation(summary = "Envoyer le résultat d'un encodage", description = "Réussite avec l'UID de la carte, ou échec avec la raison. En cas de réussite, le badge est créé")
    @ApiResponse(responseCode = "204", description = "Résultat enregistré")
    @ApiResponse(responseCode = "400", description = "Requête mal formé, ou UID manquant pour une réussite")
    @ApiResponse(responseCode = "401", description = "Clé d'API absente ou invalide")
    @ApiResponse(responseCode = "404", description = "Aucune demande en attente pour ce badge")
    @ApiResponse(responseCode = "409", description = "Carte déjà active pour un autre salarié")
    @PostMapping("/encodages")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resultatEncodage(@Valid @RequestBody EncodageResultatRequest resultat, @AuthenticationPrincipal Passerelle passerelle) {
        encodageService.terminer(passerelle.getId(), resultat);
    }

    @Operation(summary = "Exporter les droits d'accès", description = "Copie complète des badges, et des portes que chacun peut ouvrir. La passerelle la garde en local pour décider seule quand le serveur est injoignable")
    @ApiResponse(responseCode = "200", description = "Copie complète des droits")
    @ApiResponse(responseCode = "401", description = "Clé d'API absente ou invalide")
    @GetMapping("/droits")
    public ExportDroitsResponse droits() {
        return exportDroitsService.exporter();
    }

    @Operation(summary = "Envoyer un passage hors ligne", description = "Passage décidé par la passerelle pendant une panne serveur. Il est inscrit au journal sans être rejugé")
    @ApiResponse(responseCode = "204", description = "Passage enregistré, ou déjà reçu")
    @ApiResponse(responseCode = "400", description = "Requête mal formé")
    @ApiResponse(responseCode = "401", description = "Clé d'API absente ou invalide")
    @ApiResponse(responseCode = "404", description = "Numéro de porte inconnu")
    @PostMapping("/passages/hors-ligne")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void passageHorsLigne(@Valid @RequestBody PassageHorsLigneRequest requete, @AuthenticationPrincipal Passerelle passerelle) {
        passageService.enregistrerHorsLigne(requete, passerelle);
    }

    @Operation(summary = "Envoyer un pointage hors ligne", description = "Pointage fait pendant une panne du serveur. Le sens est calculé d'après son heure réelle")
    @ApiResponse(responseCode = "204", description = "Pointage enregistré, ou déjà reçu")
    @ApiResponse(responseCode = "400", description = "Requête mal formé")
    @ApiResponse(responseCode = "401", description = "Clé d'API absente ou invalide")
    @ApiResponse(responseCode = "404", description = "Badge inconnu")
    @PostMapping("/pointages/hors-ligne")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void pointageHorsLigne(@Valid @RequestBody PointageHorsLigneRequest requete, @AuthenticationPrincipal Passerelle passerelle) {
        pointageService.enregistrerHorsLigne(requete, passerelle);
    }

    @Operation(summary = "Envoyer un encodage hors ligne", description = "Badge encodé par la passerelle pendant une panne. L'ancien badge est bloqué, le nouveau est crée")
    @ApiResponse(responseCode = "204", description = "Badge enregistré, ou déjà reçu")
    @ApiResponse(responseCode = "400", description = "Requête mal formé")
    @ApiResponse(responseCode = "401", description = "Clé d'API absente ou invalide")
    @ApiResponse(responseCode = "404", description = "Ancien badge introuvable")
    @ApiResponse(responseCode = "409", description = "Le salarié ou la carte a déjà un badge actif")
    @PostMapping("/encodages/hors-ligne")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void encodageHorsLigne(@Valid @RequestBody EncodageHorsLigneRequest requete) {
        encodageService.enregistrerHorsLigne(requete);
    }
}
