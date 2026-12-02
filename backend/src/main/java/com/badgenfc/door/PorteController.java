package com.badgenfc.door;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Portes", description = "Gestion des portes de l'usine")
@RestController
@RequestMapping("/api/portes")
public class PorteController {
    private final PorteService porteService;

    public PorteController(PorteService porteService) {
        this.porteService = porteService;
    }

    @Operation(summary = "Lister les portes")
    @GetMapping
    public List<PorteResponse> lister() {
        return porteService.lister();
    }

    @Operation(summary = "Détail d'une porte")
    @ApiResponse(responseCode = "200", description = "Porte trouvée")
    @ApiResponse(responseCode = "404", description = "Porte introuvable")
    @GetMapping("/{id}")
    public PorteResponse trouver(@PathVariable Long id) {
        return porteService.trouver(id);
    }

    @Operation(summary = "Créer une porte")
    @ApiResponse(responseCode = "201", description = "Porte créée")
    @ApiResponse(responseCode = "400", description = "Champs manquants ou invalides")
    @ApiResponse(responseCode = "404", description = "Zone introuvable")
    @ApiResponse(responseCode = "409", description = "Numéro ou identifiant SVG déjà utilisé")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PorteResponse creer(@Valid @RequestBody PorteRequest requete) {
        return porteService.creer(requete);
    }

    @Operation(summary = "Modifier une porte")
    @ApiResponse(responseCode = "200", description = "Porte modifiée")
    @ApiResponse(responseCode = "400", description = "Champs manquants ou invalides")
    @ApiResponse(responseCode = "404", description = "Porte ou zone introuvable")
    @ApiResponse(responseCode = "409", description = "Numéro ou identifiant SVG déjà utilisé")
    @PutMapping("/{id}")
    public PorteResponse modifier(@PathVariable Long id, @Valid @RequestBody PorteRequest requete) {
        return porteService.modifier(id, requete);
    }

    @Operation(summary = "Supprimer une porte")
    @ApiResponse(responseCode = "204", description = "Porte supprimée")
    @ApiResponse(responseCode = "404", description = "Porte introuvable")
    @ApiResponse(responseCode = "409", description = "Porte contenant un historique de passage ou une exception utilisateur")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        porteService.supprimer(id);
    }
}
