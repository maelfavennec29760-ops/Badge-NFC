package com.badgenfc.timeclock;

import org.junit.jupiter.api.Test;

import java.time.*;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

class CalculPointageServiceTest {
    private static final ZoneId PARIS = ZoneId.of("Europe/Paris");

    // Les mêmes règles que dans appivation.yaml, écrite à la main pour le test
    private final ReglePointage regles = new ReglePointage(
            Duration.ofHours(14), // seuilOubli
            PARIS, // fuseau
            LocalTime.of(9, 0), // DebutJournee
            Duration.ofHours(4), // fenetreRetard
            Duration.ZERO, // toleranceRetard
            Duration.ofHours(7), // dureeJour
            Duration.ofHours(35) // dureeSemaine
    );

    private final CalculPointageService service = new CalculPointageService(regles);

    // "Maintenant" est fixé : le lundi suivant à midi, bien après tous les pointages de la semaine testée
    private static final Instant MAINTENANT = paris("2026-12-14T12:00");

    // Transforme une heure de Paris lisible en Instant (comme le stockerais la base)
    private static Instant paris(String dateHeure) {
        return LocalDateTime.parse(dateHeure).atZone(PARIS).toInstant();
    }

    private static Pointage entree(String dateHeure) {
        return new Pointage(UUID.randomUUID(), paris(dateHeure), SensPointage.ENTREE, false, null, null);
    }

    private static Pointage sortie(String dateHeure) {
        return new Pointage(UUID.randomUUID(), paris(dateHeure), SensPointage.SORTIE, false, null, null);
    }

    // TEST

    @Test
    void une_journee_classique_donne_une_session_terminee() {
        List<Pointage> pointages = List.of(
                entree("2026-12-07T09:00"),
                sortie("2026-12-07T17:00"));
        List<SessionTravail> sessions = service.construireSessions(pointages, MAINTENANT);
        assertThat(sessions).hasSize(1);
        SessionTravail session = sessions.getFirst();
        assertThat(session.statut()).isEqualTo(StatutSession.TERMINEE);
        assertThat(session.duree()).isEqualTo(Duration.ofHours(8));
        assertThat(session.jour()).isEqualTo(LocalDate.of(2026, 12, 7));
    }

    @Test
    void un_poste_de_nuit_est_rattache_au_jour_d_entree() {
        List<Pointage> pointages = List.of(
                entree("2026-12-07T21:00"),
                sortie("2026-12-08T05:00"));
        List<SessionTravail> sessions = service.construireSessions(pointages, MAINTENANT);
        assertThat(sessions).hasSize(1);
        SessionTravail session = sessions.getFirst();
        assertThat(session.duree()).isEqualTo(Duration.ofHours(8));
        assertThat(session.jour()).isEqualTo(LocalDate.of(2026, 12, 7));
    }

    @Test
    void une_nouvelle_entree_apres_une_session_ouverte_signale_un_oubli() {
        List<Pointage> pointages = List.of(
                entree("2026-12-07T09:00"),
                entree("2026-12-08T09:00"),
                sortie("2026-12-08T17:00"));
        List<SessionTravail> sessions = service.construireSessions(pointages, MAINTENANT);
        assertThat(sessions).hasSize(2);
        SessionTravail lundi = sessions.get(0);
        assertThat(lundi.statut()).isEqualTo(StatutSession.OUBLI);
        assertThat(lundi.duree()).isEqualTo(Duration.ZERO);
        assertThat(lundi.sortie()).isNull();
        SessionTravail mardi = sessions.get(1);
        assertThat(mardi.statut()).isEqualTo(StatutSession.TERMINEE);
        assertThat(mardi.duree()).isEqualTo(Duration.ofHours(8));
    }

    @Test
    void une_entree_sans_sortie_reste_en_cours_avant_le_seuil() {
        List<Pointage> pointages = List.of(entree("2026-12-07T09:00"));
        // 13h59 après l'entrée : encore en cours
        List<SessionTravail> avant = service.construireSessions(pointages, paris("2026-12-07T22:59"));
        // 14h01 après l'entrée : oubli
        List<SessionTravail> apres = service.construireSessions(pointages, paris("2026-12-07T23:01"));
        assertThat(avant.getFirst().statut()).isEqualTo(StatutSession.EN_COURS);
        assertThat(apres.getFirst().statut()).isEqualTo(StatutSession.OUBLI);
    }

    @Test
    void une_semaine_de_37h30_donne_2h30_d_heures_supp() {
        List<Pointage> pointages = List.of(
                entree("2026-12-07T09:00"), sortie("2026-12-07T16:30"),   // lundi 7 h 30
                entree("2026-12-08T09:00"), sortie("2026-12-08T16:30"),   // mardi 7 h 30
                entree("2026-12-09T09:00"), sortie("2026-12-09T16:30"),   // mercredi 7 h 30
                entree("2026-12-10T09:00"), sortie("2026-12-10T16:30"),   // jeudi 7 h 30
                entree("2026-12-11T09:00"), sortie("2026-12-11T16:30"));  // vendredi 7 h 30

        // N'importe quel jour de la semaine convient : ici le mercredi
        BilanSemaine bilan = service.bilanSemaine(LocalDate.of(2026, 12, 9), pointages, MAINTENANT);
        assertThat(bilan.lundi()).isEqualTo(LocalDate.of(2026, 12, 7));
        assertThat(bilan.jours()).hasSize(5);
        assertThat(bilan.heures()).isEqualTo(Duration.ofHours(37).plusMinutes(30));
        assertThat(bilan.heuresSupplementaires()).isEqualTo(Duration.ofHours(2).plusMinutes(30));
        assertThat(bilan.jours().getFirst().ecart()).isEqualTo(Duration.ofMinutes(30));
    }

    @Test
    void une_arrivee_a_9h12_donne_12_minutes_de_retard() {
        List<SessionTravail> sessions = service.construireSessions(
                List.of(entree("2026-12-07T09:12"), sortie("2026-12-07T17:00")), MAINTENANT);
        BilanJour bilan = service.bilanJour(LocalDate.of(2026, 12, 7), sessions);
        assertThat(bilan.retard()).isEqualTo(Duration.ofMinutes(12));
    }

    @Test
    void une_semaine_de_32h_ne_donne_pas_d_heures_supp() {
        List<Pointage> pointages = List.of(
                entree("2026-12-07T09:00"), sortie("2026-12-07T17:00"),   // lundi 8 h
                entree("2026-12-08T09:00"), sortie("2026-12-08T17:00"),   // mardi 8 h
                entree("2026-12-09T09:00"), sortie("2026-12-09T17:00"),   // mercredi 8 h
                entree("2026-12-10T09:00"), sortie("2026-12-10T17:00"));  // jeudi 8 h
        BilanSemaine bilan = service.bilanSemaine(LocalDate.of(2026, 12, 7), pointages, MAINTENANT);
        assertThat(bilan.heures()).isEqualTo(Duration.ofHours(32));
        assertThat(bilan.heuresSupplementaires()).isEqualTo(Duration.ZERO);
    }

    @Test
    void une_entree_a_21h_n_est_pas_un_retard() {
        List<SessionTravail> sessions = service.construireSessions(
                List.of(entree("2026-12-07T21:00"), sortie("2026-12-08T05:00")), MAINTENANT);
        BilanJour bilan = service.bilanJour(LocalDate.of(2026, 12, 7), sessions);
        assertThat(bilan.retard()).isEqualTo(Duration.ZERO);
    }

    @Test
    void une_session_du_lundi_suivant_n_est_pas_comptee() {
        List<Pointage> pointages = List.of(
                entree("2026-12-07T09:00"), sortie("2026-12-07T17:00"),   // lundi 7 : dans la semaine
                entree("2026-12-14T09:00"), sortie("2026-12-14T11:00"));  // lundi 14 : semaine suivante
        BilanSemaine bilan = service.bilanSemaine(LocalDate.of(2026, 12, 7), pointages, MAINTENANT);
        assertThat(bilan.jours()).hasSize(1);
        assertThat(bilan.heures()).isEqualTo(Duration.ofHours(8));
    }

    @Test
    void le_retard_est_juste_en_heure_d_ete() {
        // Le 6 juillet, Paris est à UTC+2 (et non UTC+1 comme en décembre)
        List<SessionTravail> sessions = service.construireSessions(
                List.of(entree("2026-07-06T09:05"), sortie("2026-07-06T17:00")), MAINTENANT);
        BilanJour bilan = service.bilanJour(LocalDate.of(2026, 7, 6), sessions);
        assertThat(bilan.retard()).isEqualTo(Duration.ofMinutes(5));
    }
}
