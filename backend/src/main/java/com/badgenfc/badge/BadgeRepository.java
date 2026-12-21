package com.badgenfc.badge;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BadgeRepository extends JpaRepository<Badge, Long> {
    // Retrouver un badge à partir de l'UUID lu sur la carte
    Optional<Badge> findByBadgeUuid(UUID badgeUuid);

    // Retrouver le badge actif d'un utilisateur (il ne peut y en avoir qu'un)
    Optional<Badge> findByUtilisateurIdAndStatut(Long utilisateurId, StatutBadge statut);

    // Tous les badges d'un utilisateur (actifs et bloqués)
    List<Badge> findByUtilisateurId(Long utilisateurId);

    // L'utilisateur a-t-il déjà un badge dans ce statut ?
    boolean existsByUtilisateurIdAndStatut(Long utilisateurId, StatutBadge statut);

    boolean existsByUidCarteAndStatut(String uidCarte, StatutBadge statut);

}
