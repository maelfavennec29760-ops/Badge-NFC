package com.badgenfc.user;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Utilisateurs", description = "Gestion des salariés et de leur rôle")
@RestController
@RequestMapping("/api/utilisateurs")
public class UtilisateurController {
    private final UtilisateurService utilisateurService;

    public UtilisateurController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    @Operation(summary = "Lister tous les utilisateurs")
    @GetMapping()
    public List<UtilisateurResponse> lister() {
        return utilisateurService.lister();
    }

    @Operation(summary = "Détail d'un utilisateur")
    @ApiResponse(responseCode = "200", description = "Utilisateur trouvé")
    @ApiResponse(responseCode = "404", description = "Utilisateur introuvable")
    @GetMapping("/{id}")
    public UtilisateurResponse trouver(@PathVariable Long id) {
        return utilisateurService.trouver(id);
    }

    @Operation(summary = "Créer un utilisateur")
    @ApiResponse(responseCode = "201", description = "Utilisateur créé")
    @ApiResponse(responseCode = "400", description = "Champs invalides")
    @ApiResponse(responseCode = "404", description = "Rôle introuvable")
    @ApiResponse(responseCode = "409", description = "Matricule déjà utilisé")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurResponse creer(@Valid @RequestBody UtilisateurRequest requete) {
        return utilisateurService.creer(requete);
    }

    @Operation(summary = "Modifier un utilisateur")
    @ApiResponse(responseCode = "200", description = "Utilisateur modifié")
    @ApiResponse(responseCode = "400", description = "Champs invalides")
    @ApiResponse(responseCode = "404", description = "Utilisateur ou rôle introuvable")
    @ApiResponse(responseCode = "409", description = "Matricule déjà utilisé par un autre utilisateur")
    @PutMapping("/{id}")
    public UtilisateurResponse modifier(@PathVariable Long id, @Valid @RequestBody UtilisateurRequest requete) {
        return utilisateurService.modifier(id, requete);
    }

    @Operation(summary = "Désactiver un utilisateur")
    @ApiResponse(responseCode = "200", description = "Utilisateur désactivé")
    @ApiResponse(responseCode = "404", description = "Utilisateur introuvable")
    @PatchMapping("/{id}/desactiver")
    public UtilisateurResponse desactiver(@PathVariable Long id) {
        return utilisateurService.desactiver(id);
    }


    @Operation(summary = "Accorder une porte en exception")
    @ApiResponse(responseCode = "200", description = "Porte ajoutée")
    @ApiResponse(responseCode = "404", description = "Utilisateur ou porte introuvable")
    @PostMapping("/{id}/portes/{porteId}")
    public UtilisateurResponse ajouterPorte(@PathVariable Long id, @PathVariable Long porteId) {
        return utilisateurService.ajouterPorte(id, porteId);
    }

    @Operation(summary = "Retirer une porte en exception")
    @ApiResponse(responseCode = "200", description = "Porte retirée")
    @ApiResponse(responseCode = "404", description = "Utilisateur ou porte introuvable")
    @DeleteMapping("/{id}/portes/{porteId}")
    public UtilisateurResponse retirerPorte(@PathVariable Long id, @PathVariable Long porteId) {
        return utilisateurService.retirerPorte(id, porteId);
    }
}
