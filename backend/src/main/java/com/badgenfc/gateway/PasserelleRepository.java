package com.badgenfc.gateway;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasserelleRepository extends JpaRepository<Passerelle, Long> {
    //  Retrouver une passerelle par son nom
    Optional<Passerelle> findByNom(String nom);
}
