package com.badgenfc.timeclock;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PointageRepository extends JpaRepository<Pointage, Long> {
    // Anti-doublon : ce pointage a-t-il déjà été reçu ?
    boolean existsByevenementUuid(UUID evenementUuid);
}
