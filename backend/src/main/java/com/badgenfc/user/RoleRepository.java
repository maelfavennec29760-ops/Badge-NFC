package com.badgenfc.user;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoleRepository extends JpaRepository<Role, Long> {
    boolean existsByGroupeId(Long groupeId);
    boolean existsByNom(String nom);
    boolean existsByNomAndIdNot(String nom, Long id);
    boolean existsByZonesId(Long zoneId);
    @Override
    @EntityGraph(attributePaths = {"groupe", "zones"})
    List<Role> findAll();
}
