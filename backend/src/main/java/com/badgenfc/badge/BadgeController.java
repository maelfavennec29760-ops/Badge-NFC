package com.badgenfc.badge;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Badges", description = "Consultation, blocage et déblocage des badges")
@RestController
@RequestMapping("/api/badges")
public class BadgeController {
    private final BadgeService badgeService;
    private final EncodageService encodageService;

    public BadgeController(BadgeService badgeService, EncodageService encodageService) {
        this.badgeService = badgeService;
        this.encodageService = encodageService;
    }

    @Operation(summary = "Lister les badges d'un utilisateur")
    @ApiResponse(responseCode = "200", description = "Liste des badges (vide si l'utilisateur n'en a pas)")
    @ApiResponse(responseCode = "400", description = "Paramètre utilisateurId manquant ou invalide")
    @ApiResponse(responseCode = "404", description = "Utilisateur introuvable")
    @GetMapping
    public List<BadgeResponse> listerParUtilisateur(@RequestParam Long utilisateurId) {
        return badgeService.listerParUtilisateur(utilisateurId);
    }

    @Operation(summary = "Détail d'un badge")
    @ApiResponse(responseCode = "200", description = "Badge trouvé")
    @ApiResponse(responseCode = "404", description = "Badge introuvable")
    @GetMapping("/{id}")
    public BadgeResponse trouver(@PathVariable Long id) {
        return badgeService.trouver(id);
    }

    @Operation(summary = "Bloquer un badge (perdu, volé, départ...)")
    @ApiResponse(responseCode = "200", description = "Badge bloqué")
    @ApiResponse(responseCode = "400", description = "Motif manquant ou invalide")
    @ApiResponse(responseCode = "404", description = "Badge introuvable")
    @ApiResponse(responseCode = "409", description = "Badge déjà bloqué")
    @PatchMapping("/{id}/bloquer")
    public BadgeResponse bloquer(@PathVariable Long id, @Valid @RequestBody BlocageRequest requete) {
        return badgeService.bloquer(id, requete);
    }

    @Operation(summary = "Débloquer un badge")
    @ApiResponse(responseCode = "200", description = "Badge débloqué")
    @ApiResponse(responseCode = "404", description = "Badge introuvable")
    @ApiResponse(responseCode = "409", description = "Badge déjà actif ou l'utilisateur a déjà un autre badge actif")
    @PatchMapping("/{id}/debloquer")
    public BadgeResponse debloquer(@PathVariable Long id) {
        return badgeService.debloquer(id);
    }

    @Operation(summary = "Demander l'encodage d'un badge", description = "Transmet la demande à la passerelle ; le badge est créé quand elle renvoie le résultat")
    @ApiResponse(responseCode = "202", description = "Demande transmise à la passerelle")
    @ApiResponse(responseCode = "400", description = "Utilisateur ou passerelle manquant")
    @ApiResponse(responseCode = "404", description = "Utilisateur introuvable")
    @ApiResponse(responseCode = "409", description = "Badge actif existant ou passerelle déconnectée")
    @PostMapping("/encodage")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public EncodageResponse encoder(@Valid @RequestBody EncodageRequest requete) {
        return new EncodageResponse(encodageService.demander(requete));
    }
}
