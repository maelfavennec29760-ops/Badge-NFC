package com.badgenfc.gateway;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Passerelle", description = "Création des passerelles et de leur clé d'API")
@RestController
@RequestMapping("/api/passerelles")
public class PasserelleController {
    private final PasserelleService passerelleService;

    public PasserelleController(PasserelleService passerelleService) {
        this.passerelleService = passerelleService;
    }

    @Operation(summary = "Créer une passerelle", description = "Renvoie la clé d'API en clair. Elle ne sera plus jamais affichée : à copier tout de suite")
    @ApiResponse(responseCode = "201", description = "Passerelle créée")
    @ApiResponse(responseCode = "400", description = "Nom manquant ou trop long")
    @ApiResponse(responseCode = "409", description = "Une passerelle utilise déjà ce nom")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PasserelleCreeeResponse creer(@Valid @RequestBody PasserelleRequest requete) {
        return passerelleService.creer(requete.nom());
    }

    @GetMapping("/connectees")
    public List<PasserelleResponse> connectees() {
        return passerelleService.listerConnectees();
    }
}
