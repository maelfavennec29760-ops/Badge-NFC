package com.badgenfc.access;

import com.badgenfc.badge.Badge;
import com.badgenfc.badge.BadgeRepository;
import com.badgenfc.badge.MotifBlocage;
import com.badgenfc.badge.SignatureBadge;
import com.badgenfc.door.Porte;
import com.badgenfc.door.Zone;
import com.badgenfc.user.Groupe;
import com.badgenfc.user.Role;
import com.badgenfc.user.Utilisateur;
import org.checkerframework.checker.guieffect.qual.UI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.rmi.server.UID;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import static com.badgenfc.access.ResultatAcces.AUTORISE;
import static com.badgenfc.access.ResultatAcces.REFUSE;
import static org.assertj.core.api.Assertions.as;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DecisionAccesServiceTest {
    private static final ZoneId PARIS = ZoneId.of("Europe/Paris");
    // Mercredi 2 décembre 2026, 11h à Paris
    private static final Clock MERCREDI = Clock.fixed(Instant.parse("2026-12-02T10:00:00Z"), PARIS);
    // Dimanche 6 décembre 2026, 11h à Paris
    private static final Clock DIMANCHE = Clock.fixed(Instant.parse("2026-12-06T10:00:00Z"), PARIS);
    private static final String UID_CARTE = "04A1B2C3D4E5F6";

    // Faux repository : il renverra ce qu'on lui dit dans chaque test
    @Mock
    private BadgeRepository badgeRepository;

    // Vraie signature, avec une clé réservée aux tests
    private final SignatureBadge signature = new SignatureBadge("Lmv5zudMI5iGJU4HI3kUPyGWDd8XnRuUY6jIkQsjlTI=");

    private Zone atelier;
    private Porte porteAtelier;
    private Role role;
    private Utilisateur utilisateur;
    private Badge badge;
    private String contenuBadge;

    // Lancée avant CHAQUE test : une situation de départ où tout est autorisé
    @BeforeEach
    void preparer() {
        atelier = new Zone("Atelier");
        ReflectionTestUtils.setField(atelier, "id", 1L);
        porteAtelier = new Porte(1, "Porte atelier", "porte-1", atelier);
        ReflectionTestUtils.setField(porteAtelier, "id", 10L);
        role = new Role("Opérateur", new Groupe("Production"));
        role.getZones().add(atelier);
        utilisateur = new Utilisateur("M001", "Dupont", "Paul", role);
        UUID badgeUuid = UUID.randomUUID();
        badge = new Badge(badgeUuid, UID_CARTE, utilisateur);
        // Le texte qui serait écrit sur la carte : "uuid.signature"
        contenuBadge = signature.signer(badgeUuid.toString());
    }

    // Construit le service avec l'horloge voulue
    private DecisionAccesService service(Clock horloge) {
        return new DecisionAccesService(signature, badgeRepository, horloge);
    }

    @Test
    void un_badge_valide_a_une_porte_de_sa_zone_est_autorise() {
        // Quand le service cherchera ce badge, le repository le renverra
        when(badgeRepository.findByBadgeUuid(badge.getBadgeUuid())).thenReturn(Optional.of(badge));
        DecisionAcces decision = service(MERCREDI).decider(contenuBadge, UID_CARTE, porteAtelier);
        assertThat(decision.resultat()).isEqualTo(AUTORISE);
        assertThat(decision.motif()).isNull();
    }

    @Test
    void un_contenu_mal_signe_est_refuse_sans_interroger_la_base() {
        DecisionAcces decision = service(MERCREDI).decider("Faux-contenu.abc123", UID_CARTE, porteAtelier);
        assertThat(decision.resultat()).isEqualTo(REFUSE);
        assertThat(decision.motif()).isEqualTo(MotifRefus.SIGNATURE_INVALIDE);
        // La base n'est jamais intérrogée
        verify(badgeRepository, never()).findByBadgeUuid(any());
    }

    @Test
    void un_badge_absent_de_la_base_est_refuse() {
        when(badgeRepository.findByBadgeUuid(badge.getBadgeUuid())).thenReturn(Optional.empty());
        DecisionAcces decision = service(MERCREDI).decider(contenuBadge, UID_CARTE, porteAtelier);
        assertThat(decision.motif()).isEqualTo(MotifRefus.BADGE_INCONNU);
        assertThat(decision.utilisateur()).isNull();
    }

    @Test
    void un_badge_bloque_est_refuse() {
        badge.bloquer(MotifBlocage.DEPART);
        when(badgeRepository.findByBadgeUuid(badge.getBadgeUuid())).thenReturn(Optional.of(badge));
        DecisionAcces decision = service(MERCREDI).decider(contenuBadge, UID_CARTE, porteAtelier);
        assertThat(decision.motif()).isEqualTo(MotifRefus.BADGE_BLOQUE);
    }

    @Test
    void un_contenu_copie_sur_une_carte_est_refuse() {
        when(badgeRepository.findByBadgeUuid(badge.getBadgeUuid())).thenReturn(Optional.of(badge));
        // Le bon contenu signé, mais lu sur une autre puce
        DecisionAcces decision = service(MERCREDI).decider(contenuBadge, "ABC123", porteAtelier);
        assertThat(decision.resultat()).isEqualTo(REFUSE);
        assertThat(decision.motif()).isEqualTo(MotifRefus.CARTE_NON_CORRESPONDANTE);
    }

    @Test
    void un_utilisateur_desactive_est_refuse() {
        utilisateur.setActif(false);
        when(badgeRepository.findByBadgeUuid(badge.getBadgeUuid())).thenReturn(Optional.of(badge));
        DecisionAcces decision = service(MERCREDI).decider(contenuBadge, UID_CARTE, porteAtelier);
        assertThat(decision.resultat()).isEqualTo(REFUSE);
        assertThat(decision.motif()).isEqualTo(MotifRefus.UTILISATEUR_INACTIF);
    }

    @Test
    void une_porte_hors_des_zones_du_role_est_refusee() {
        // Une autre zone, que le rôle "Opérateur" n'a pas
        Zone bureaux = new Zone("Bureaux");
        ReflectionTestUtils.setField(bureaux, "id", 2L);
        Porte porteBureau = new Porte(2, "Porte bureaux", "porte-2", bureaux);
        ReflectionTestUtils.setField(porteBureau, "id", 20L);
        when(badgeRepository.findByBadgeUuid(badge.getBadgeUuid())).thenReturn(Optional.of(badge));
        DecisionAcces decision = service(MERCREDI).decider(contenuBadge, UID_CARTE, porteBureau);
        assertThat(decision.resultat()).isEqualTo(REFUSE);
        assertThat(decision.motif()).isEqualTo(MotifRefus.ACCES_NON_AUTORISE);
    }

    @Test
    void le_dimanche_un_role_sans_acces_dimanche_est_refuse() {
        when(badgeRepository.findByBadgeUuid(badge.getBadgeUuid())).thenReturn(Optional.of(badge));
        DecisionAcces decision = service(DIMANCHE).decider(contenuBadge, UID_CARTE, porteAtelier);
        assertThat(decision.resultat()).isEqualTo(REFUSE);
        assertThat(decision.motif()).isEqualTo(MotifRefus.FERMETURE_DIMANCHE);
    }

    @Test
    void une_porte_accordee_en_exception_est_autorisee_hors_des_zones_du_role() {
        Zone bureaux = new Zone("Bureaux");
        ReflectionTestUtils.setField(bureaux, "id", 2L);
        Porte porteBureau = new Porte(2, "Porte bureaux", "porte-2", bureaux);
        ReflectionTestUtils.setField(porteBureau, "id", 20L);
        utilisateur.getPortesEnException().add(porteBureau);
        when(badgeRepository.findByBadgeUuid(badge.getBadgeUuid())).thenReturn(Optional.of(badge));
        DecisionAcces decision = service(MERCREDI).decider(contenuBadge, UID_CARTE, porteBureau);
        assertThat(decision.resultat()).isEqualTo(AUTORISE);
    }

    @Test
    void le_dimanche_un_role_avec_acces_dimanche_est_autorise() {
        utilisateur.getRole().setAccesDimanche(true);
        when(badgeRepository.findByBadgeUuid(badge.getBadgeUuid())).thenReturn(Optional.of(badge));
        DecisionAcces decision = service(DIMANCHE).decider(contenuBadge, UID_CARTE, porteAtelier);
        assertThat(decision.resultat()).isEqualTo(AUTORISE);
    }

    @Test
    void un_uid_lu_en_minuscules_est_accepte() {
        when(badgeRepository.findByBadgeUuid(badge.getBadgeUuid())).thenReturn(Optional.of(badge));
        DecisionAcces decision = service(MERCREDI).decider(contenuBadge, UID_CARTE.toLowerCase(), porteAtelier);
        assertThat(decision.resultat()).isEqualTo(AUTORISE);
    }

    @Test
    void un_identifiant_signe_qui_n_est_pas_un_uuid_est_refuse_sans_planter() {
        // Une carte de test, signée avec la bonne clé, mais sans UUID
        String contenuCarteDeTest = signature.signer("BADGE-TEST-0001");
        DecisionAcces decision = service(MERCREDI).decider(contenuCarteDeTest, UID_CARTE, porteAtelier);
        assertThat(decision.resultat()).isEqualTo(REFUSE);
        assertThat(decision.motif()).isEqualTo(MotifRefus.BADGE_INCONNU);
    }
}
