package com.badgenfc.badge;

import java.time.Instant;
import java.util.UUID;

public record BadgeResponse(
        Long id,
        UUID badgeUuid,
        String uidCarte,
        StatutBadge statut,
        MotifBlocage motifBlocage,
        Instant encodeLe,
        Instant bloqueLe,
        Long utilisateurId
) {
    public static BadgeResponse depuis(Badge b) {
        return new BadgeResponse(
                b.getId(),
                b.getBadgeUuid(),
                b.getUidCarte(),
                b.getStatut(),
                b.getMotifBlocage(),
                b.getEncodeLe(),
                b.getBloqueLe(),
                b.getUtilisateur().getId()
        );
    }
}
