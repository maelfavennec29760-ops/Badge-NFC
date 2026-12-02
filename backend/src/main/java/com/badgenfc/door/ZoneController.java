package com.badgenfc.door;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Zones", description = "Gestion des zones de l'usine")
@RestController
@RequestMapping("/api/zones")
public class ZoneController {
    private final ZoneService zoneService;

    public ZoneController(ZoneService zoneService) { this.zoneService = zoneService; }

    @Operation(summary = "Lister les zones")
    @GetMapping
    public List<ZoneResponse> lister() { return zoneService.lister(); }

    @Operation(summary = "Détail d'une zone")
    @ApiResponse(responseCode = "200", description = "Zone trouvée")
    @ApiResponse(responseCode = "404", description = "Zone introuvable")
    @GetMapping("/{id}")
    public ZoneResponse trouver(@PathVariable Long id) { return zoneService.trouver(id); }

    @Operation(summary = "Créer une zone")
    @ApiResponse(responseCode = "201", description = "Zone créée")
    @ApiResponse(responseCode = "400", description = "Nom manquant ou trop long")
    @ApiResponse(responseCode = "409", description = "Nom déjà utilisé")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ZoneResponse creer(@Valid @RequestBody ZoneRequest requete) {
        return zoneService.creer(requete);
    }

    @Operation(summary = "Renommer une zone")
    @ApiResponse(responseCode = "200", description = "Zone renommée")
    @ApiResponse(responseCode = "400", description = "Nom manquant ou trop long")
    @ApiResponse(responseCode = "404", description = "Zone introuvable")
    @ApiResponse(responseCode = "409", description = "Nom déjà utilisé")
    @PutMapping("/{id}")
    public ZoneResponse modifier(@PathVariable Long id, @Valid @RequestBody ZoneRequest requete) {
        return zoneService.modifier(id, requete);
    }

    @Operation(summary = "Supprimer une zone")
    @ApiResponse(responseCode = "204", description = "Zone supprimée")
    @ApiResponse(responseCode = "404", description = "Zone introuvable")
    @ApiResponse(responseCode = "409", description = "Zone contenant des portes ou attribuée à un ou plusieurs rôles")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        zoneService.supprimer(id);
    }

}
