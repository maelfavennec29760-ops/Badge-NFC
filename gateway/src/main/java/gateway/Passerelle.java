package gateway;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.smartcardio.CardException;

@Component
public class Passerelle implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(Passerelle.class);
    private final LecteurNfc lecteur;

    public Passerelle(LecteurNfc lecteur) {
        this.lecteur = lecteur;
    }

    @Override
    public void run (String... args) throws Exception {
        if(!lecteur.connecter()) {
            log.error("Aucun lecteur NFC détecté. Branche-le puis relance la passerelle");
            return;
        }
        log.info("Lecteur connecté : {}", lecteur.nomLecteur());
        log.info("En attente de cartes...");
        while (true) {
            if(lecteur.attendreCarte(1000)) {
                try {
                    String uid = lecteur.lireUid();
                    log.info("Carte détectée : UID {}", uid);
                } catch (CardException e) {
                    log.warn("Lecture impossible : {}", e.getMessage());
                }
                lecteur.attendreRetrait(0);
            }
        }
    }
}
