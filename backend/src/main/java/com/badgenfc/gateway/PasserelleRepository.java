package com.badgenfc.gateway;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasserelleRepository extends JpaRepository<Passerelle, Long> {
    // Retrouve une passerelle ACTIVE à partir du hachage de sa clé
    Optional<Passerelle> findByCleApiHashAndActifTrue(String cleApiHash);

    boolean existsByNom(String nom);
}
