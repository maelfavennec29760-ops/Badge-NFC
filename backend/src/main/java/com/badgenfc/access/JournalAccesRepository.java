package com.badgenfc.access;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JournalAccesRepository extends JpaRepository<JournalAcces, Long> {
    // Anti-doublon : ce passage a-t-il déjà été reçu ?
    boolean existsByEvenementUuid(UUID evenementUuid);
    boolean existsByPorteId(Long porteId);
}
