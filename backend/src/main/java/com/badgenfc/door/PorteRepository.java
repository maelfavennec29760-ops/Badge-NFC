package com.badgenfc.door;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PorteRepository extends JpaRepository<Porte, Long> {
    boolean existsByZoneId(Long zoneId);
}
