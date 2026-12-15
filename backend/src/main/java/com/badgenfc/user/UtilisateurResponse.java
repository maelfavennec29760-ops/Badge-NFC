package com.badgenfc.user;

import com.badgenfc.badge.Badge;
import com.badgenfc.badge.StatutBadge;
import com.badgenfc.door.Porte;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public record UtilisateurResponse(
        Long id,
        String matricule,
        String nom,
        String prenom,
        String service,
        boolean actif,
        Long roleId,
        String roleNom,
        Set<Long> portesEnExceptionIds,
        String photoUrl,
        StatutBadge statutBadge,
        Instant creeLe
) {
    public static UtilisateurResponse depuis(Utilisateur u, List<Badge> badges) {
        // On n'expose jamais le chemin sur le disque, seulement l'url de l'API
        String photoUrl = u.getPhotoPath() == null
                ? null
                : "/api/utilisateurs/" + u.getId() + "/photo";
        // On transforme le Set<Porte> en Set<Long>
        Set<Long> porteIds = u.getPortesEnException().stream()
                .map(Porte::getId)
                .collect(Collectors.toSet());
        return new UtilisateurResponse(
                u.getId(),
                u.getMatricule(),
                u.getNom(),
                u.getPrenom(),
                u.getService(),
                u.isActif(),
                u.getRole().getId(),
                u.getRole().getNom(),
                porteIds,
                photoUrl,
                statutDe(badges),
                u.getCreeLe()
        );
    }

    private static StatutBadge statutDe(List<Badge> badges) {
        if (badges.isEmpty()) {
            return null;
        }
        if (badges.stream().anyMatch(b -> b.getStatut() == StatutBadge.ACTIF)) {
            return StatutBadge.ACTIF;
        }
        return StatutBadge.BLOQUE;
    }
}
