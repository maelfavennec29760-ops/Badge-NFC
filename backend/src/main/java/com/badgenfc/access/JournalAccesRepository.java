package com.badgenfc.access;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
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

    // Purge RGPD : supprime les passages trop anciens et renvoie leur nombres
    @Modifying
    @Query("DELETE FROM JournalAcces j WHERE j.horodatage < :limite")
    int supprimerAvant(@Param("limite") Instant limite);
}
