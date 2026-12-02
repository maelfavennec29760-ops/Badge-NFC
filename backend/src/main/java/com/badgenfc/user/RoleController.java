package com.badgenfc.user;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Rôles", description = "Gestion des rôles et de leur groupe")
@RestController
@RequestMapping("/api/roles")
public class RoleController {
    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @Operation(summary = "Lister les rôles")
    @GetMapping
    public List<RoleResponse> lister() {
        return roleService.lister();
    }

    @Operation(summary = "Détail d'un rôle")
    @ApiResponse(responseCode = "200", description = "Rôle trouvé")
    @ApiResponse(responseCode = "404", description = "Rôle introuvable")
    @GetMapping("/{id}")
    public RoleResponse trouver(@PathVariable Long id) {
        return roleService.trouver(id);
    }

    @Operation(summary = "Créer un rôle")
    @ApiResponse(responseCode = "201", description = "Rôle créé")
    @ApiResponse(responseCode = "400", description = "Champs manquants ou invalides")
    @ApiResponse(responseCode = "404", description = "Groupe introuvable")
    @ApiResponse(responseCode = "409", description = "Nom déjà utilisé")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoleResponse creer(@Valid @RequestBody RoleRequest requete) {
        return roleService.creer(requete);
    }

    @Operation(summary = "Modifier un rôle")
    @ApiResponse(responseCode = "200", description = "Rôle modifié")
    @ApiResponse(responseCode = "400", description = "Champs manquants ou invalides")
    @ApiResponse(responseCode = "404", description = "Rôle ou groupe introuvable")
    @ApiResponse(responseCode = "409", description = "Nom déjà utilisé")
    @PutMapping("/{id}")
    public RoleResponse modifier(@PathVariable Long id, @Valid @RequestBody RoleRequest requete) {
        return roleService.modifier(id, requete);
    }

    @Operation(summary = "Supprimer un rôle")
    @ApiResponse(responseCode = "204", description = "Rôle supprimé")
    @ApiResponse(responseCode = "404", description = "Rôle introuvable")
    @ApiResponse(responseCode = "409", description = "Rôle encore attribué à des utilisateurs")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        roleService.supprimer(id);
    }
}
