package com.badgenfc.user;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Groupes", description = "Gestion des groupes et des rôles")
@RestController
@RequestMapping("/api/groupes")
public class GroupeController {
    private final GroupeService groupeService;

    public GroupeController(GroupeService groupeService) {
        this.groupeService = groupeService;
    }

    @Operation(summary = "Lister des groupes")
    @GetMapping
    public List<GroupeResponse> lister() {
        return groupeService.lister();
    }

    @Operation(summary = "Détail d'un groupe")
    @ApiResponse(responseCode = "200", description = "Groupe trouvé")
    @ApiResponse(responseCode = "404", description = "Groupe introuvable")
    @GetMapping("/{id}")
    public GroupeResponse trouver(@PathVariable Long id) {
        return groupeService.trouver(id);
    }

    @Operation(summary = "Créer un groupe")
    @ApiResponse(responseCode = "200", description = "Groupe créé")
    @ApiResponse(responseCode = "400", description = "Nom manquant ou trop long")
    @ApiResponse(responseCode = "409", description = "Nom déjà utilisé")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GroupeResponse creer(@Valid @RequestBody GroupeRequest requete) {
        return groupeService.creer(requete);
    }

    @Operation(summary = "Renommer un groupe")
    @ApiResponse(responseCode = "200", description = "Groupe renommé")
    @ApiResponse(responseCode = "400", description = "Nom manquant ou trop long")
    @ApiResponse(responseCode = "404", description = "Groupe introuvable")
    @ApiResponse(responseCode = "409", description = "Nom déjà utilisé")
    @PutMapping("/{id}")
    public GroupeResponse modifier(@PathVariable Long id, @Valid @RequestBody GroupeRequest requete) {
        return groupeService.modifier(id, requete);
    }

    @Operation(summary = "Supprimer un groupe")
    @ApiResponse(responseCode = "200", description = "Groupe supprimé")
    @ApiResponse(responseCode = "404", description = "Groupe introuvable")
    @ApiResponse(responseCode = "409", description = "Le groupe contient encore des rôles")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        groupeService.supprimer(id);
    }

}
