package gateway;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;

import javax.smartcardio.CardException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;


@Component
@ConditionalOnProperty(name = "passerelle.lecture-active", havingValue = "true", matchIfMissing = true)
public class Passerelle implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(Passerelle.class);
    private final LecteurNfc lecteur;
    private final ConfigPasserelle configPasserelle;
    private final MenuDemarrage menu;
    private final ClientServeur client;
    private final Affichage affichage;
    private final FluxServeur flux;
    private final DecisionLocale decisionLocale;
    private final EtatServeur etat;
    private final FileAttente fileAttente;
    private final SignatureBadge signature;
    private final DroitsLocaux droitsLocaux;
    private ModeFonctionnement mode;

    private static final long DELAI_ENCODAGE_MS = 30_000;

    public Passerelle(LecteurNfc lecteur, MenuDemarrage menu, ConfigPasserelle configPasserelle, ClientServeur client, Affichage affichage, FluxServeur flux, DecisionLocale decisionLocale, EtatServeur etat, FileAttente fileAttente, SignatureBadge signature, DroitsLocaux droitsLocaux) {
        this.lecteur = lecteur;
        this.menu = menu;
        this.configPasserelle = configPasserelle;
        this.client = client;
        this.affichage = affichage;
        this.flux = flux;
        this.decisionLocale = decisionLocale;
        this.etat = etat;
        this.fileAttente = fileAttente;
        this.signature = signature;
        this.droitsLocaux = droitsLocaux;
    }

    @Override
    public void run(String... args) {
        List<String> manquants = configPasserelle.manquants();
        if (!manquants.isEmpty()) {
            log.error("Configuration incomplète. À renseigner dans le .env : {}", manquants);
            return;
        }
        mode = configPasserelle.modeImpose()
                ? ModeFonctionnement.depuisTexte(configPasserelle.mode())
                : menu.choisir();
        log.info("Serveur : {}", configPasserelle.urlServeur());
        log.info("Passerelle démarrée en mode {}", mode.description());
        flux.demarrer();
        while (true) {
            if (!lecteur.connecter()) {
                log.warn("Aucun lecteur NFC détecté. Nouvel essai dans 3 secondes...");
                pause(3000);
                continue;
            }
            log.info("Lecteur connecté : {}", lecteur.nomLecteur());
            log.info("En attente de carte...");
            affichage.pret(mode.description(), configPasserelle.urlServeur(), lecteur.nomLecteur());
            try {
                lireEnBoucle();
            } catch (CardException e) {
                log.warn("Lecteur perdu ({}). Tentative de reconnexion...", e.getMessage());
                pause(3000);
            }
        }
    }

    // Lit les cartes une par une. S'arrête (par une exception) si le lecteur disparaît
    private void lireEnBoucle() throws CardException {
        while (true) {
            DemandeEncodage demande = flux.prendreDemande();
            if (demande != null) {
                encoder(demande);
                continue; // On repart pour un tour, en mode normal
            }
            if (menu.entreeAppuyee()) {
                encoderManuellement();
                continue;
            }
            if (lecteur.attendreCarte(1000)) {
                try {
                    String uid = lecteur.lireUid();
                    String contenu = lireContenuOuVide();
                    ReponseServeur reponse = envoyer(uid, contenu);
                    if (reponse.autorise()) {
                        log.info("AUTORISÉ - {} {}", reponse.salarie(), reponse.sens() != null ? reponse.sens() : "");
                        affichage.autorise(mode.description(), reponse.salarie(), reponse.sens());
                        lecteur.signalerAutorise();
                    } else {
                        log.info("REFUSÉ - {} ({})", reponse.salarie() != null ? reponse.salarie() : "Badge inconnu", reponse.motif());
                        affichage.refuse(mode.description(), reponse.salarie(), reponse.motif());
                        lecteur.signalerRefuse();
                    }
                } catch (ServeurException e) {
                    log.warn("{} : accès refusé par sécurité", e.getMessage());
                    affichage.serveurInjoignable(mode.description());
                    lecteur.signalerRefuse();
                } catch (CardException e) {
                    log.warn("Lecture impossible (carte retirée trop vite ?) : {}", e.getMessage());
                }
                lecteur.attendreRetrait(0);
            }
        }
    }

    // Mode encodage : attend une carte, écrit le badge, le relit pour vérifier
    private void encoder(DemandeEncodage demande) throws CardException {
        affichage.encodage(demande.nomAffiche(), demande.contenu());
        log.info("Encodage pour {} : posez une carte...", demande.nomAffiche());
        if (!lecteur.attendreCarte(DELAI_ENCODAGE_MS)) {
            log.warn("Encodage abandonné : aucune carte posée en {} secondes", DELAI_ENCODAGE_MS / 1000);
            transmettre(ResultatEncodage.echec(demande.badgeUuid(), "Aucune carte posée"));
            affichage.encodageEchoue("Aucune carte posée");
            return;
        }
        try {
            String uid = ecrireEtVerifie(demande.contenu());
            if (uid != null) {
                if (transmettre(ResultatEncodage.reussite(demande.badgeUuid(), uid))) {
                    log.info("Badge encodé et vérifié pour {} (carte {})", demande.nomAffiche(), uid);
                    affichage.encodageReussi(demande.nomAffiche());
                    lecteur.signalerAutorise();
                } else {
                    affichage.encodageEchoue("Carte écrite mais non enregistrée : serveur injoignable");
                    lecteur.signalerRefuse();
                }
            } else {
                log.error("Encodage pour {} : la relecture ne correspond pas", demande.nomAffiche());
                transmettre(ResultatEncodage.echec(demande.badgeUuid(), "Vérification échouée"));
                affichage.encodageEchoue("Vérification échouée");
                lecteur.signalerRefuse();
            }
        } catch (CardException e) {
            log.warn("Écriture impossible (carte retirée trop tôt ?) : {}", e.getMessage());
            transmettre(ResultatEncodage.echec(demande.badgeUuid(), "Carte retirée trop tôt"));
            affichage.encodageEchoue("Carte retirée trop tôt");
            lecteur.signalerRefuse();
        }
        lecteur.attendreRetrait(0);
    }

    // Fabrique et écrit un nouveau badge sans le serveur, à la place de l'ancien
    private void encoderHorsLigne(DroitBadge ancien) throws CardException {
        UUID nouveauUuid = UUID.randomUUID();
        String contenu = signature.signer(nouveauUuid.toString());
        affichage.encodage(ancien.salarie(), contenu);
        if (!lecteur.attendreCarte(DELAI_ENCODAGE_MS)) {
            affichage.encodageEchoue("Aucune carte posée");
            return;
        }
        try {
            String uid = ecrireEtVerifie(contenu);
            if (uid == null) {
                affichage.encodageEchoue("Vérification échouée");
                lecteur.signalerRefuse();
            } else {
                droitsLocaux.remplacerBadge(ancien, nouveauUuid, uid);
                log.info("Badge encodé hors ligne pour {} (carte {})", ancien.salarie(), uid);
                affichage.encodageReussi(ancien.salarie());
                lecteur.signalerAutorise();
            }
        } catch (CardException e) {
            log.warn("Écriture impossible : {}", e.getMessage());
            affichage.encodageEchoue("Carte retirée trop tôt");
        } catch (DataAccessException e) {
            log.error("Badge écrit mais non enregistré : {}", e.getMessage());
            affichage.encodageEchoue("Carte écrite mais non enregistrée");
        }
        lecteur.attendreRetrait(0);
    }

    // Encodage au clavier, quand le serveur est en panne : remplace un badge perdu
    private void encoderManuellement() throws CardException {
        if (!etat.horsLigne()) {
            System.out.println("  Serveur en ligne : encodez le badge depuis le site web");
            return;
        }
        if (!configPasserelle.pinCorrect(menu.demanderPin())) {
            log.warn("Encodage manuel refusé : PIN incorrect");
            affichage.encodageEchoue("PIN incorrect");
            pause(3000); // Délai pour éviter le brute force agréssif
            return;
        }
        DroitBadge ancien = menu.choisirSalarie(droitsLocaux.listerRemplacable());
        if (ancien == null) return;
        encoderHorsLigne(ancien);
    }

    // Construit la demande selon le mode, et l'envoie au serveur
    private ReponseServeur envoyer(String uid, String contenu) throws ServeurException {
        UUID evenementUuid = UUID.randomUUID();
        Instant maintenant = Instant.now();
        return switch (mode.mode()) {
            case PORTE -> passerLaPorte(
                    new DemandePassage(evenementUuid, maintenant, uid, contenu, mode.numeroPorte()));
            case POINTEUSE -> pointer(
                    new DemandePointage(evenementUuid, maintenant, uid, contenu));
        };
    }

    // Met le programme en pause pendant "ms" millisecondes
    private void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Une carte vierge ou d'un autre type ne se lit pas : on envoie un contenu vide,
    // et c'est le serveur qui refuse (SIGNATURE_INVALIDE) et l'inscrit au journal
    private String lireContenuOuVide() {
        try {
            return lecteur.lireContenuBadge();
        } catch (CardException e) {
            log.debug("Contenu illisible : {}", e.getMessage());
            return "";
        }
    }

    // Envoie le résultat au serveur. Renvoie false s'il n'a pas pu l'enregistrer
    private boolean transmettre(ResultatEncodage resultat) {
        try {
            client.envoyerResultat(resultat);
            return true;
        } catch (ServeurException e) {
            log.warn("Résultat de l'encodage non transmis : {}", e.getMessage());
            return false;
        }
    }

    // Demande au serveur. S'il est en panne, la passerelle décide seule avec sa copie locale
    private ReponseServeur passerLaPorte(DemandePassage demande) throws ServeurException {
        try {
            ReponseServeur reponse = client.envoyerPassage(demande);
            etat.changer(true);
            return reponse;
        } catch (ServeurInjoignableException e) {
            log.info("{} : décision locale", e.getMessage());
            etat.changer(false);
            ReponseServeur reponse = decisionLocale.decider(demande.contenuBadge(), demande.uidCarte(), demande.numeroPorte());
            garderTrace(demande, reponse);
            return reponse;
        }
    }

    // Demande au serveur. S'il est en panne, le pointage est gardé et le sens sera calculé plus tard
    private ReponseServeur pointer(DemandePointage demande) throws ServeurException {
        try {
            ReponseServeur reponse = client.envoyerPointage(demande);
            etat.changer(true);
            return reponse;
        } catch (ServeurInjoignableException e) {
            log.info("{} : pointage hors ligne", e.getMessage());
            etat.changer(false);
            ReponseServeur reponse = decisionLocale.decider(demande.contenuBadge(), demande.uidCarte(), null);
            if (reponse.autorise()) {
                garderPointage(demande);
            }
            return reponse;
        }
    }

    // Range le passage hors ligne, pour l'envoyer au retour du serveur
    private void garderTrace(DemandePassage demande, ReponseServeur reponse) {
        String badgeUuid = signature.verifier(demande.contenuBadge()).orElse(null);
        try {
            fileAttente.ajouter(new PassageHorsLigne(
                    demande.evenementUuid(),
                    demande.horodatage(),
                    demande.uidCarte(),
                    badgeUuid,
                    demande.numeroPorte(),
                    reponse.resultat(),
                    reponse.motif()
            ));
        } catch (DataAccessException e) {
            log.error("Passage hors ligne non enregistré : {}", e.getMessage());
        }
    }

    // Range le pointage. S'il ne peut pas être gardé, on refuse plutôt que de le perdre en silence
    private void garderPointage(DemandePointage demande) throws ServeurException {
        UUID badgeUuid = UUID.fromString(signature.verifier(demande.contenuBadge()).orElseThrow());
        try {
            fileAttente.ajouterPointage(new PointageHorsLigne(demande.evenementUuid(), demande.horodatage(), badgeUuid));
        } catch (DataAccessException e) {
            throw new ServeurException("Pointage hors ligne non enregistré", e);
        }
    }

    // Ecrit la carte posée, puis la relit. Renvoie son UID, ou null si la relecture ne correspond pas
    private String ecrireEtVerifie(String contenu) throws CardException {
        int total = FormatBadge.BLOCS.length * 2; // Ecriture + vérification
        AtomicInteger fait = new AtomicInteger();
        lecteur.ecrireContenuBadge(contenu,
                () -> affichage.progression("Écriture", fait.incrementAndGet(), total));
        String relu = lecteur.lireContenuBadge(
                () -> affichage.progression("Vérification", fait.incrementAndGet(), total));
        return relu.equals(contenu) ? lecteur.lireUid() : null;
    }
}
