package com.badgenfc.timeclock;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

// Heures : somme des sessions TERMINEE du jour
// Écart : heures - durée de référence (positif ou négatif), à titre d'information
// Retard : zéro s'il n'y a pas de retard
// Oubli : vrai si au moins une session du jour est en oubli
public record BilanJour(
        LocalDate jour,
        List<SessionTravail> sessions,
        Duration heures,
        Duration ecart,
        Duration retard,
        boolean oubli
) {
}
