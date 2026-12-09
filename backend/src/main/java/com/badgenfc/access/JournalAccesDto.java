package com.badgenfc.access;

import com.badgenfc.user.Utilisateur;

import java.time.Instant;

public record JournalAccesDto(
        Long id,
        Instant horodatage,
        ResultatAcces resultat,
        MotifRefus motif,
        String uidCarte,
        boolean horsLigne,
        Long porteId,
        String porteNom,
        Long utilisateurId,
        String utilisateurNom
) {
    // Convertit une entité en DTO. A appeler dans une transaction (porte et utilisateur sont LAZY)
    public static JournalAccesDto depuis(JournalAcces journal) {
        Utilisateur utilisateur = journal.getUtilisateur();
        return new JournalAccesDto(
                journal.getId(),
                journal.getHorodatage(),
                journal.getResultat(),
                journal.getMotif(),
                journal.getUidCarte(),
                journal.isHorsLigne(),
                journal.getPorte().getId(),
                journal.getPorte().getNom(),
                utilisateur == null ? null : utilisateur.getId(),
                utilisateur == null ? null : utilisateur.getPrenom() + " " + utilisateur.getNom()
        );
    }
}
