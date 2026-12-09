package com.badgenfc.access;

import com.badgenfc.timeclock.ReglePointage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Service
public class JournalConsultationService {
    private final JournalAccesRepository journalAccesRepository;
    private final ZoneId fuseau;

    public JournalConsultationService(JournalAccesRepository journalAccesRepository, ReglePointage regles) {
        this.journalAccesRepository = journalAccesRepository;
        this.fuseau = regles.fuseau();
    }

    // Recherche dans le journal. Chaque filtre est facultatif : null = pas de filtre
    @Transactional(readOnly = true)
    public Page<JournalAccesDto> rechercher(LocalDate debut, LocalDate fin, Long porteId, Long utilisateurId, ResultatAcces resultat, Pageable pageable) {
        List<Specification<JournalAcces>> filtres = new ArrayList<>();
        if (debut != null) {
            filtres.add(JournalSpecifications.aPartirDe(debut.atStartOfDay(fuseau).toInstant()));
        }
        if (fin != null) {
            // "fin" est inclus : on prend tout ce qui est AVANT le lendemain à minuit
            filtres.add(JournalSpecifications.avant(fin.plusDays(1).atStartOfDay(fuseau).toInstant()));
        }
        if (porteId != null) {
            filtres.add(JournalSpecifications.porte(porteId));
        }
        if (utilisateurId != null) {
            filtres.add(JournalSpecifications.utilisateur(utilisateurId));
        }
        if (resultat != null) {
            filtres.add(JournalSpecifications.resultat(resultat));
        }
        return journalAccesRepository.findAll(Specification.allOf(filtres), pageable)
                .map(JournalAccesDto::depuis);
    }

}
