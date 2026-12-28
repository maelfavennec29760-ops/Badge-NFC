package gateway;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DecisionLocaleTest {
    private static final ZoneId PARIS = ZoneId.of("Europe/Paris");
    private static final Clock MERCREDI = Clock.fixed(Instant.parse("2026-12-02T10:00:00Z"), PARIS);
    private static final Clock DIMANCHE = Clock.fixed(Instant.parse("2026-12-06T10:00:00Z"), PARIS);
    private static final String CARTE = "04A2B3C4";
    private static final UUID BADGE = UUID.randomUUID();

    // Thomas : badge actif, porte 2 seulement, pas d'accès le dimanche
    private static final DroitBadge THOMAS = droit(false, true, false);

    @Mock
    private DroitsLocaux droitsLocaux;

    private final SignatureBadge signature =
            new SignatureBadge(new ConfigPasserelle("", "", "cle-de-test-uniquement", "", ""));

    private static DroitBadge droit(boolean bloque, boolean actif, boolean accesDimanche) {
        return new DroitBadge(BADGE, CARTE, bloque, "Thomas Le Gall", actif, accesDimanche, List.of(2));
    }

    // Présente un badge bien signé, avec les droits copiés dans la passerelle
    private ReponseServeur badger(Clock jour, DroitBadge droit, String uidLu, Integer porte) {
        when(droitsLocaux.trouver(BADGE)).thenReturn(Optional.of(droit));
        return presenter(jour, signature.signer(BADGE.toString()), uidLu, porte);
    }

    // Présente un contenu de carte quelconque
    private ReponseServeur presenter(Clock jour, String contenu, String uidLu, Integer porte) {
        return new DecisionLocale(signature, droitsLocaux, jour).decider(contenu, uidLu, porte);
    }

    @Test
    void bonBadge_ouvreLaPorte() {
        ReponseServeur reponse = badger(MERCREDI, THOMAS, CARTE, 2);

        assertThat(reponse.autorise()).isTrue();
        assertThat(reponse.salarie()).isEqualTo("Thomas Le Gall");
    }

    @Test
    void signatureFausse_estRefusee() {
        assertRefus(presenter(MERCREDI, BADGE + ".fausse-signature", CARTE, 2), "SIGNATURE_INVALIDE");
    }

    @Test
    void identifiantInvalide_estInconnu() {
        assertRefus(presenter(MERCREDI, signature.signer("pas-un-uuid"), CARTE, 2), "BADGE_INCONNU");
    }

    @Test
    void badgeAbsentDeLaCopieLocale_estInconnu() {
        when(droitsLocaux.trouver(BADGE)).thenReturn(Optional.empty());

        assertRefus(presenter(MERCREDI, signature.signer(BADGE.toString()), CARTE, 2), "BADGE_INCONNU");
    }

    @Test
    void badgeBloque_estRefuse() {
        assertRefus(badger(MERCREDI, droit(true, true, false), CARTE, 2), "BADGE_BLOQUE");
    }

    // Contenu recopié sur une autre carte : l'UID ne correspond plus
    @Test
    void badgeCopieSurUneAutreCarte_estRefuse() {
        assertRefus(badger(MERCREDI, THOMAS, "04FFFFFF", 2), "CARTE_NON_CORRESPONDANTE");
    }

    @Test
    void salarieInactif_estRefuse() {
        assertRefus(badger(MERCREDI, droit(false, false, false), CARTE, 2), "UTILISATEUR_INACTIF");
    }

    @Test
    void porteInterdite_estRefusee() {
        assertRefus(badger(MERCREDI, THOMAS, CARTE, 7), "ACCES_NON_AUTORISE");
    }

    @Test
    void dimanche_estRefuse() {
        assertRefus(badger(DIMANCHE, THOMAS, CARTE, 2), "FERMETURE_DIMANCHE");
    }

    @Test
    void dimancheAvecAccesSpecial_ouvreLaPorte() {
        assertThat(badger(DIMANCHE, droit(false, true, true), CARTE, 2).autorise()).isTrue();
    }

    // Pointeuse : aucune porte à vérifier
    @Test
    void pointeuse_reconnaitLeSalarie() {
        assertThat(badger(MERCREDI, THOMAS, CARTE, null).autorise()).isTrue();
    }

    private static void assertRefus(ReponseServeur reponse, String motif) {
        assertThat(reponse.autorise()).isFalse();
        assertThat(reponse.motif()).isEqualTo(motif);
    }
}
