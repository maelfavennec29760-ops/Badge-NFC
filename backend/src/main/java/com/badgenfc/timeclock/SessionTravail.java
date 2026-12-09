package com.badgenfc.timeclock;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;

// Une entrée et la sortie qui la suit, rattaché au jour local de l'entrée
// Sortie est null si la session est EN_COURS ou en OUBLI, durée vaut alors 0
public record SessionTravail(
        LocalDate jour,
        Instant entree,
        Instant sortie,
        Duration duree,
        StatutSession statut
) {
}
