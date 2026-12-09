package com.badgenfc.access;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.Optional;
import java.util.UUID;

public interface JournalAccesRepository extends JpaRepository<JournalAcces, Long>, JpaSpecificationExecutor<JournalAcces> {
    // Anti-doublon : ce passage a-t-il déjà été reçu ?
    Optional<JournalAcces> findByEvenementUuid(UUID evenementUuid);
    boolean existsByPorteId(Long porteId);

    // Charge la porte et l'utilisateur dans la même requête que le journal
    @Override
    @EntityGraph(attributePaths = {"porte", "utilisateur"})
    Page<JournalAcces> findAll(Specification<JournalAcces> specification, Pageable pageable);
}
