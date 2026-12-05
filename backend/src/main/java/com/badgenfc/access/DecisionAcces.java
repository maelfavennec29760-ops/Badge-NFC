package com.badgenfc.access;

import com.badgenfc.user.Utilisateur;

// Résultat d'une demande d'accès
// Motif est null si l'accès est autorisé, l'utilisateur est null si le badge est inconnu
public record DecisionAcces(ResultatAcces resultat, MotifRefus motif, Utilisateur utilisateur) {
    public static DecisionAcces autorise(Utilisateur utilisateur) {
        return new DecisionAcces(ResultatAcces.AUTORISE, null, utilisateur);
    }

    public static DecisionAcces refuse(MotifRefus motif, Utilisateur utilisateur) {
        return new DecisionAcces(ResultatAcces.REFUSE, motif, utilisateur);
    }

}
