package com.badgenfc.timeclock;

import com.badgenfc.access.JournalAcces;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PointageRepository extends JpaRepository<Pointage, Long> {
    // Anti-doublon : ce pointage a-t-il déjà été reçu ?
    Optional<Pointage> findByEvenementUuid(UUID evenementUuid);

    // Dernier pointage d'un salarié, pour déduire le sens du suivant
    Optional<Pointage> findFirstByUtilisateurIdOrderByHorodatageDesc(Long utilisateurId);
}
