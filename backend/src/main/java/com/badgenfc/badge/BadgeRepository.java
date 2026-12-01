package com.badgenfc.badge;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface BadgeRepository extends JpaRepository<Badge, Long> {
    // Retrouver un badge à partir de l'UUID lu sur la carte
    Optional<Badge> findByBadgeUuid(UUID badgeUuid);

    // Retrouver le badge actif d'un utilisateur (il ne peut y en avoir qu'un)
    Optional<Badge> findByUtilisateurIdAndStatut(Long utilisateurId, StatutBadge statut);
}
