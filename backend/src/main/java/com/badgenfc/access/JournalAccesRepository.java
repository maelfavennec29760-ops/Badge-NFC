package com.badgenfc.access;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JournalAccesRepository extends JpaRepository<JournalAcces, Long> {
    // Anti-doublon : ce passage a-t-il déjà été reçu ?
    Optional<JournalAcces> findByEvenementUuid(UUID evenementUuid);
    boolean existsByPorteId(Long porteId);
}
