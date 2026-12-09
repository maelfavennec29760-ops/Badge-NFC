package com.badgenfc.access;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@Tag(name = "Journal des accès", description = "Consultation des passages aux portes, autorisés et refusés (administration)")
@RestController
@RequestMapping("/api/journal")
public class JournalController {
    private final JournalConsultationService journalConsultationService;

    public JournalController(JournalConsultationService journalConsultationService) {
        this.journalConsultationService = journalConsultationService;
    }

    @Operation(summary = "Rechercher dans le journal des accès", description = "Tous les filtres sont facultatifs et se combinent. Les dates sont incluses "
                                                                                + "(heure de Paris). Par défaut : 20 lignes par pages, les plus récentes en premier")
    @ApiResponse(responseCode = "200", description = "Une page du journal")
    @ApiResponse(responseCode = "400", description = "Paramètre invalide (date, résultat...)", content = @Content)
    @ApiResponse(responseCode = "401", description = "Token JWT absent ou invalide", content = @Content)
    @GetMapping
    public PagedModel<JournalAccesDto> rechercher(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
            @RequestParam(required = false) Long porteId,
            @RequestParam(required = false) Long utilisateurId,
            @RequestParam(required = false) ResultatAcces resultat,
            @ParameterObject
            @PageableDefault(size = 20, sort = "horodatage", direction = Sort.Direction.DESC) Pageable pageable) {
                return new PagedModel<>(journalConsultationService.rechercher(debut, fin, porteId, utilisateurId, resultat, pageable));
    }

}
