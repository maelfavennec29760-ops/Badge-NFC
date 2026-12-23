package com.badgenfc.timeclock;

import com.badgenfc.access.JournalAcces;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PointageRepository extends JpaRepository<Pointage, Long> {
    // Anti-doublon : ce pointage a-t-il déjà été reçu ?
    Optional<Pointage> findByEvenementUuid(UUID evenementUuid);

    // Dernier pointage d'un salarié, pour déduire le sens du suivant
    Optional<Pointage> findFirstByUtilisateurIdOrderByHorodatageDesc(Long utilisateurId);

    // Pointage d'un salarié sur une période, du plus ancien au plus récent (pour les calculs)
    List<Pointage> findByUtilisateurIdAndHorodatageBetweenOrderByHorodatageAsc(Long UtilisateurId, Instant debut, Instant fin);

    // Les entrées récentes qui n'ont été suivies d'aucun autre pointage du même salarié
    // JOIN FETCH : charge le salarié dans la même requête
    @Query("""
        SELECT p FROM Pointage p
        JOIN FETCH p.utilisateur
        WHERE p.sens = :sens
          AND p.horodatage > :limite
          AND NOT EXISTS (
              SELECT suivant.id FROM Pointage suivant
              WHERE suivant.utilisateur = p.utilisateur
                AND suivant.horodatage > p.horodatage
          )
        ORDER BY p.horodatage DESC
        """)
    List<Pointage> trouverDerniersPointages(@Param("sens") SensPointage sens, @Param("limite") Instant limite);

    // Dernier pointage d'un salarié AVANT une heure donnée, pour un pointage reçu en retard
    Optional<Pointage> findFirstByUtilisateurIdAndHorodatageBeforeOrderByHorodatageDesc(Long utilisateur, Instant horodatage);

    @Modifying
    @Query("DELETE FROM Pointage p WHERE p.horodatage < :limite")
    int supprimerPointages(@Param("limite") Instant limite);
}
