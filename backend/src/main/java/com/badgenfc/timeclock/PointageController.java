package com.badgenfc.timeclock;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Tag(name = "Pointage", description = "Consultation des pointages et des bilans d'heures (administration)")
@RestController
@RequestMapping("/api/pointages")
public class PointageController {
    private final BilanPointageService bilanPointageService;

    public PointageController(BilanPointageService bilanPointageService) {
        this.bilanPointageService = bilanPointageService;
    }

    @Operation(summary = "Bilan de la semaine d'un salarié", description = "Heures par jour et sur la semaine, écart à la durée de référence, retards, "
                                                                        + "oublis de pointage et heures supplémentaires. La semaine va du lundi au dimanche "
                                                                        + "et contient la date donnée. Une session de nuit compte pour le jour de son entrée"
    )
    @ApiResponse(responseCode = "200", description = "Bilan calculé (les jours sans pointage n'apparaissent pas")
    @ApiResponse(responseCode = "400", description = "Paramètre manquant ou date invalide")
    @ApiResponse(responseCode = "401", description = "Token JWT absent ou invalide")
    @GetMapping("/bilan-semaine")
    public BilanSemaine bilanSemaine(@RequestParam Long utilisateurId, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)LocalDate date) {
        return bilanPointageService.bilanSemaine(utilisateurId, date);
    }
}
