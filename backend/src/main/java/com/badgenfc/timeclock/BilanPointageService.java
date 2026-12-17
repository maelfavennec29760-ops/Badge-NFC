package com.badgenfc.timeclock;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Service
public class BilanPointageService {
    private final PointageRepository pointageRepository;
    private final CalculPointageService calculPointageService;
    private final ReglePointage regles;

    public BilanPointageService(PointageRepository pointageRepository, CalculPointageService calculPointageService, ReglePointage regles) {
        this.pointageRepository = pointageRepository;
        this.calculPointageService = calculPointageService;
        this.regles = regles;
    }

    // Bilan de la semaine (du lundi au dimanche) qui contient "jourQuelconque", pour un salarié*
    @Transactional(readOnly = true)
    public BilanSemaine bilanSemaine(Long utilisateurId, LocalDate jourQuelconque) {
        LocalDate lundi = jourQuelconque.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        // Lundi 0h à Paris, converti en Instant pour la requête
        Instant debut = lundi.atStartOfDay(regles.fuseau()).toInstant();
        // Lundi suivant 0h, + le seuil d'oubli : pour retrouver la sortie d'une session commencée dimanche soir
        Instant fin = lundi.plusWeeks(1).atStartOfDay(regles.fuseau()).toInstant()
                .plus(regles.seuilOubli());
        List<Pointage> pointages = pointageRepository
                .findByUtilisateurIdAndHorodatageBetweenOrderByHorodatageAsc(utilisateurId, debut, fin);
        return calculPointageService.bilanSemaine(jourQuelconque, pointages, Instant.now());
    }

    // Les salariés présents sur le site en ce moment
    @Transactional(readOnly = true)
    public List<PresentResponse> presents() {
        Instant limite = Instant.now().minus(regles.seuilOubli());
        return pointageRepository.trouverDerniersPointages(SensPointage.ENTREE, limite).stream()
                .map(p -> new PresentResponse(p.getUtilisateur().getId(), p.getUtilisateur().getPrenom() + " " + p.getUtilisateur().getNom(),  p.getHorodatage()))
                .toList();
    }
}
