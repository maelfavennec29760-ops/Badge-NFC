package com.badgenfc.door;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PorteRepository extends JpaRepository<Porte, Long> {
    boolean existsByZoneId(Long zoneId);
    boolean existsByNumero(Integer numero);
    boolean existsByNumeroAndIdNot(Integer numero, Long id);
    boolean existsBySvgId(String svgId);
    boolean existsBySvgIdAndIdNot(String svgId, Long id);
    Optional<Porte> findByNumero (Integer numero);
    @Override
    @EntityGraph(attributePaths = {"zone"})
    List<Porte> findAll();
}
