package com.badgenfc.auth;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AdminUserRepository extends JpaRepository<AdminUser, Long> {
    // Retrouver l'admin qui se connecte
    Optional<AdminUser> findByIdentifiant(String identifiant);
}
