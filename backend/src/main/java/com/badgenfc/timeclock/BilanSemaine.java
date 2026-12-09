package com.badgenfc.timeclock;


import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

// Lundi : premier jour de la semaine
// Heures : somme des heures des jours
// Heures supplémentaires : heures travaillées au-delà de la durée hebdomadaire (35h par défaut)
public record BilanSemaine(
        LocalDate lundi,
        List<BilanJour> jours,
        Duration heures,
        Duration heuresSupplementaires
) {
}
