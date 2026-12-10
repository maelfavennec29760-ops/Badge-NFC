package gateway;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import org.slf4j.Logger;

@Component
@ConditionalOnProperty(name = "passerelle.ecrire-badge")
public class OutilEcritureBadge implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(OutilEcritureBadge.class);
    private final LecteurNfc lecteur;
    private final String contenu;

    public OutilEcritureBadge(LecteurNfc lecteur, @Value("${passerelle.ecrire-badge}") String contenu) {
        this.lecteur = lecteur;
        this.contenu = contenu;
    }

    @Override
    public void run(String... args) throws Exception {
        if(!lecteur.connecter()) {
            log.error("Aucun lecteur NFC détecté.");
            return;
        }
        log.info("Poser la carte à encoder sur le lecteur...");
        while (!lecteur.attendreCarte(1000)) {

        }
        lecteur.ecrireContenuBadge(contenu);
        String relu = lecteur.lireContenuBadge();
        if(relu.equals(contenu)) {
            log.info("Carte encodée et vérifiée. UID : {}", lecteur.lireUid());
            lecteur.signalerAutorise();
        } else {
            log.error("La relecture ne correspond pas : {}", relu);
            lecteur.signalerRefuse();
        }
    }
}
