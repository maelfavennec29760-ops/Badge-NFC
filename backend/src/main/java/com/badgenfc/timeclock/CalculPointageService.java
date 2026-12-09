package com.badgenfc.timeclock;

import org.springframework.stereotype.Service;

import java.time.*;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
public class CalculPointageService {
    private final ReglePointage regles;

    public CalculPointageService(ReglePointage regles) {
        this.regles = regles;
    }

    // Transforme les pointages d'un salarié (triés du plus ancien au plus récent) en sessions
    // "maintenant" sert à savoir si une entrée sans sortie est EN_COURS ou en OUBLI
    public List<SessionTravail> construireSessions(List<Pointage> pointages, Instant maintenant) {
        List<SessionTravail> sessions = new ArrayList<>();
        Instant entreeOuverte = null; // entrée en attente de sa sortie
        for (Pointage pointage : pointages) {
            if (pointage.getSens() == SensPointage.ENTREE) {
                if (entreeOuverte != null) {
                    // Nouvelle entrée alors qu'une session était encore ouverte : la sortie a été oubliée
                    sessions.add(sessionSansSortie(entreeOuverte, StatutSession.OUBLI));
                }
                entreeOuverte = pointage.getHorodatage();
            } else if (entreeOuverte != null) {
                // Sortie : elle ferme la session ouverte
                sessions.add(sessionTerminee(entreeOuverte, pointage.getHorodatage()));
                entreeOuverte = null;
            }
        }
        // Une entrée reste ouverte à la fin : en cours, ou oubli si elle dépasse le seuil
        if (entreeOuverte != null) {
            Duration depuisEntree = Duration.between(entreeOuverte, maintenant);
            StatutSession statut = depuisEntree.compareTo(regles.seuilOubli()) > 0
                    ? StatutSession.OUBLI
                    : StatutSession.EN_COURS;
            sessions.add(sessionSansSortie(entreeOuverte, statut));
        }
        return sessions;
    }

    // Bilan d'une semaine (du lundi au dimanche) content "jourQuelconque"
    // Les pointages doivent couvrir la semaine, plus le seuil d'oubli après le dimanche,
    // pour retrouver la sortie d'une session de nuit commencée dimanche soir
    public BilanSemaine bilanSemaine(LocalDate jourQuelconque, List<Pointage> pointages, Instant maintenant) {
        LocalDate lundi = jourQuelconque.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate lundiSuivant = lundi.plusWeeks(1);
        // Sessions de la semaine, regroupées par jour (TreeMap : les jours restent dans l'ordre)
        Map<LocalDate, List<SessionTravail>> sessionsParJour = construireSessions(pointages, maintenant).stream()
                .filter(session -> !session.jour().isBefore(lundi) && session.jour().isBefore(lundiSuivant))
                .collect(Collectors.groupingBy(SessionTravail::jour, TreeMap::new, Collectors.toList()));
        List<BilanJour> jours = sessionsParJour.entrySet().stream()
                .map(entree -> bilanJour(entree.getKey(), entree.getValue()))
                .toList();
        Duration heures = jours.stream()
                .map(BilanJour::heures)
                .reduce(Duration.ZERO, Duration::plus);
        Duration heuresSupplementaires = heures.compareTo(regles.dureeSemaine()) > 0
                ? heures.minus(regles.dureeSemaine())
                : Duration.ZERO;
        return new BilanSemaine(lundi, jours, heures, heuresSupplementaires);
    }

    // Bilan d'un jour à partir de ses sessions (triées par heure d'entrée)
    public BilanJour bilanJour(LocalDate jour, List<SessionTravail> sessionsDuJour) {
        Duration heures = sessionsDuJour.stream()
                .filter(session -> session.statut() == StatutSession.TERMINEE)
                .map(SessionTravail::duree)
                .reduce(Duration.ZERO, Duration::plus);
        Duration ecart = heures.minus(regles.dureeJour());
        Duration retard = calculerRetard(sessionsDuJour);
        boolean oubli = sessionsDuJour.stream()
                .anyMatch(session -> session.statut() == StatutSession.OUBLI);
        return new BilanJour(jour, sessionsDuJour, heures, ecart, retard, oubli);
    }

    // Méthodes internes

    private SessionTravail sessionTerminee(Instant entree, Instant sortie) {
        return new SessionTravail(jourLocal(entree), entree, sortie,
                Duration.between(entree, sortie), StatutSession.TERMINEE);
    }

    private SessionTravail sessionSansSortie(Instant entree, StatutSession statut) {
        return new SessionTravail(jourLocal(entree), entree, null, Duration.ZERO, statut);
    }

    private LocalDate jourLocal(Instant instant) {
        return instant.atZone(regles.fuseau()).toLocalDate();
    }

    // Retard = première entrée du jour après début + tolérance,
    // mais seulement si elle tombe dans la fenêtre de retard (sinon, c'est un autre horaire)
    private Duration calculerRetard(List<SessionTravail> sessionsDuJour) {
        if (sessionsDuJour.isEmpty()) {
            return Duration.ZERO;
        }
        LocalTime premiereEntree = sessionsDuJour.getFirst().entree()
                .atZone(regles.fuseau())
                .toLocalTime();
        LocalTime limite = regles.debutJournee().plus(regles.toleranceRetard());
        LocalTime finFenetre = regles.debutJournee().plus(regles.fenetreRetard());
        if (!premiereEntree.isAfter(limite) || premiereEntree.isAfter(finFenetre)) {
            return Duration.ZERO;
        }
        return Duration.between(regles.debutJournee(), premiereEntree);
    }
}

