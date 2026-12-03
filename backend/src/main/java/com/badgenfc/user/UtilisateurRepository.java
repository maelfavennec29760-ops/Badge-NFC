package com.badgenfc.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    // Retrouver un salarié par son matricule
    Optional<Utilisateur> findByMatricule(String matricule);

    // Vérfier qu'un matricule est libre avant de créer un salarié (erreur 409 sinon)
    boolean existsByMatricule(String matricule);

    // Verifier qu'il existe un utilisateur qui à ce rôle
    boolean existsByRoleId(Long roleId);

    boolean existsByPortesEnExceptionId(Long porteId);

    boolean existsByMatriculeAndIdNot(String matricule, Long id);
}
