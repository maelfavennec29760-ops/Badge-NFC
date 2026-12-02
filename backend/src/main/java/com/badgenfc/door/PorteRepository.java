package com.badgenfc.door;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PorteRepository extends JpaRepository<Porte, Long> {
    boolean existsByZoneId(Long zoneId);
    boolean existsByNumero(Integer numero);
    boolean existsByNumeroAndIdNot(Integer numero, Long id);
    boolean existsBySvgId(String svgId);
    boolean existsBySvgIdAndIdNot(String svgId, Long id);
}
