package com.badgenfc.user;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
    boolean existsByGroupeId(Long groupeId);
    boolean existsByNom(String nom);
    boolean existsByNomAndIdNot(String nom, Long id);
    boolean existsByZonesId(Long zoneId);
}
