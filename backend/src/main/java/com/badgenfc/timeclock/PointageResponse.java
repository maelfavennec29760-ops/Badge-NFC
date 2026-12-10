package com.badgenfc.timeclock;

import com.badgenfc.access.MotifRefus;
import com.badgenfc.access.ResultatAcces;

// Réponse envoyée à la pointeuse
// resultat : AUTORISE si le badge est reconnu, REFUSE sinon (sans motif, comme pour les portes)
// sens : ENTREE ou SORTIE, pour l'afficher au salarié, null si le badge est refusé
public record PointageResponse(ResultatAcces resultat, SensPointage sens, String salarie, MotifRefus motif) {
}
