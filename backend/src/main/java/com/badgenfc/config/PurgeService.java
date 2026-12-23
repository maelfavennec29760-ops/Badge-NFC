package com.badgenfc.config;

import com.badgenfc.access.JournalAccesRepository;
import com.badgenfc.timeclock.PointageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;

@Service
public class PurgeService {
    private static final Logger log = LoggerFactory.getLogger(PurgeService.class);

    private final JournalAccesRepository journal;
    private final PointageRepository pointages;
    private final ReglePurge regles;
    private final Clock horloge;

    public PurgeService(JournalAccesRepository journal, PointageRepository pointages, ReglePurge regles, Clock horloge) {
        this.journal = journal;
        this.pointages = pointages;
        this.regles = regles;
        this.horloge = horloge;
    }

    // Chaque nuit à 3h30
    @Scheduled(cron = "0 30 3 * * *", zone = "Europe/Paris")
    @Transactional
    public void purger() {
        int nbPassages = journal.supprimerAvant(limite(regles.journal()));
        int nbPointages = pointages.supprimerPointages(limite(regles.pointages()));
        log.info("Purge RGPD : {} passages et {} pointages supprimé", nbPassages, nbPointages);
    }

    // Aujourd'hui moins la durée de conservation, à minuit
    private Instant limite(Period duree) {
        return LocalDate.now(horloge)
                .minus(duree)
                .atStartOfDay(horloge.getZone())
                .toInstant();
    }
}
