package gateway;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.smartcardio.CardException;
import java.util.List;


@Component
@ConditionalOnProperty(name = "passerelle.lecture-active", havingValue = "true", matchIfMissing = true)
public class Passerelle implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(Passerelle.class);
    private final LecteurNfc lecteur;
    private final ConfigPasserelle configPasserelle;
    private final MenuDemarrage menu;
    private ModeFonctionnement mode;

    public Passerelle(LecteurNfc lecteur, MenuDemarrage menu, ConfigPasserelle configPasserelle) {
        this.lecteur = lecteur;
        this.menu = menu;
        this.configPasserelle = configPasserelle;
    }

    @Override
    public void run(String... args) {
        List<String> manquants = configPasserelle.manquants();
        if(!manquants.isEmpty()) {
            log.error("Configuration incomplète. À renseigner dans le .env : {}", manquants);
            return;
        }
        mode = configPasserelle.modeImpose()
                ? ModeFonctionnement.depuisTexte(configPasserelle.mode())
                : menu.choisir();
        log.info("Serveur : {}", configPasserelle.urlServeur());
        log.info("Passerelle démarrée en mode {}", mode.description());
        while (true) {
            if (!lecteur.connecter()) {
                log.warn("Aucun lecteur NFC détecté. Nouvel essai dans 3 secondes...");
                pause(3000);
                continue;
            }
            log.info("Lecteur connecté : {}", lecteur.nomLecteur());
            log.info("En attente de carte...");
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
            if (lecteur.attendreCarte(1000)) {
                try {
                    String uid = lecteur.lireUid();
                    log.info("Carte détectée : UID {}", uid);
                    log.info("Type de carte : {}", lecteur.typeCarte());
                    if ("MIFARE Classic 1K".equals(lecteur.typeCarte())) {
                        log.info("Accès autorisé");
                        lecteur.signalerAutorise();
                    } else {
                        log.info("Accès refusé");
                        lecteur.signalerRefuse();
                    }
                } catch (CardException e) {
                    log.warn("Lecture impossible (carte retirée trop vite ?) : {}", e.getMessage());
                }
                lecteur.attendreRetrait(0);
            }
        }
    }


    // Met le programme en pause pendant "ms" millisecondes
    private void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
