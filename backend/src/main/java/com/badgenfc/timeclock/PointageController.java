package com.badgenfc.timeclock;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

@Tag(name = "Pointage", description = "Consultation des pointages et des bilans d'heures (administration)")
@RestController
@RequestMapping("/api/pointages")
public class PointageController {
    private final BilanPointageService bilanPointageService;
    private final ExportPointageService exportPointageService;

    public PointageController(BilanPointageService bilanPointageService, ExportPointageService exportPointageService) {
        this.bilanPointageService = bilanPointageService;
        this.exportPointageService = exportPointageService;
    }

    @Operation(summary = "Bilan de la semaine d'un salarié", description = "Heures par jour et sur la semaine, écart à la durée de référence, retards, "
            + "oublis de pointage et heures supplémentaires. La semaine va du lundi au dimanche "
            + "et contient la date donnée. Une session de nuit compte pour le jour de son entrée"
    )
    @ApiResponse(responseCode = "200", description = "Bilan calculé (les jours sans pointage n'apparaissent pas")
    @ApiResponse(responseCode = "400", description = "Paramètre manquant ou date invalide")
    @ApiResponse(responseCode = "401", description = "Token JWT absent ou invalide")
    @GetMapping("/bilan-semaine")
    public BilanSemaine bilanSemaine(@RequestParam Long utilisateurId, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return bilanPointageService.bilanSemaine(utilisateurId, date);
    }

    @Operation(summary = "Exporter le bilan de la semaine en CSV", description = "Une ligne par session, compatible Excel (séparateur point-virgule, UTF-8 avec BOM)")
    @ApiResponse(responseCode = "200", description = "Fichier CSV")
    @ApiResponse(responseCode = "404", description = "Utilisateur introuvable")
    @GetMapping("/bilan-semaine/export.csv")
    public ResponseEntity<byte[]> exporterCSV(@RequestParam Long utilisateurId, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        String csv = exportPointageService.exporterSemaineCsv(utilisateurId, date);
        String nomFichier = "pointages-" + utilisateurId + "-" + date.with(DayOfWeek.MONDAY) + ".csv";
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(nomFichier).build().toString())
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }

    @Operation(summary = "Exporter le bilan de la semaine en Excel", description = "Fichier .xlsx : en-tête en gras, oublis surlignés, colonne ajustées")
    @ApiResponse(responseCode = "200", description = "Fichier Excel")
    @ApiResponse(responseCode = "404", description = "Utilisateur introuvable")
    @GetMapping("/bilan-semaine/export.xlsx")
    public ResponseEntity<byte[]> exporterExcel(@RequestParam Long utilisateurId, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        byte[] fichier = exportPointageService.exporterSemaineExcel(utilisateurId, date);
        String nomFichier = "pointages-" + utilisateurId + "-" + date.with(DayOfWeek.MONDAY) + ".xlsx";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(nomFichier).build().toString())
                .body(fichier);
    }

    @Operation(summary = "Salarié présent sur le site", description = "Salariés dont le dernier pointage est une entrée")
    @ApiResponse(responseCode = "200", description = "Liste des présent (vide si personne n'est sur le site)")
    @ApiResponse(responseCode = "401", description = "Token JWT absent ou invalide")
    @GetMapping("/presents")
    public List<PresentResponse> presents() {
        return bilanPointageService.presents();
    }
}
