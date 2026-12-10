package com.badgenfc.access;

// Réponse envoyée à la passerelle : seulement le verdict
// Le motif d'un refus reste dans le journal, réservé aux admins
public record PassageResponse(ResultatAcces resultat, String salarie, MotifRefus motif) {
}
