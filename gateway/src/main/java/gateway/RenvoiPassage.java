package gateway;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RenvoiPassage {
    private static final Logger log = LoggerFactory.getLogger(RenvoiPassage.class);
    private final FileAttente fileAttente;
    private final ClientServeur client;

    public RenvoiPassage(FileAttente fileAttente, ClientServeur client) {
        this.fileAttente = fileAttente;
        this.client = client;
    }

    // Envoie les passages en attente. Appelé au retour du serveur, et toutes les minutes par sécurité
    @Scheduled(fixedDelay = 60_000)
    public synchronized void renvoyer() {
        for (EncodageHorsLigne encodage : fileAttente.listerEncodages()) {
            try {
                client.envoyerEncodageHorsLigne(encodage);
                fileAttente.supprimerEncodage(encodage.badgeUuid());
                log.info("Encodage hors ligne transmis : {}", encodage.badgeUuid());
            } catch (ServeurInjoignableException e) {
                log.info("Envoi interrompu, le serveur est de nouveau injoignable");
                return;
            } catch (ServeurException e) {
                log.error("Encodage {} refusé par le serveur : {}", encodage.badgeUuid(), e.getMessage());
            }
        }
        for (PassageHorsLigne passage : fileAttente.lister()) {
            try {
                client.envoyerPassageHorsLigne(passage);
                fileAttente.supprimer(passage.evenementUuid());
                log.info("Passage hors ligne transmis : {}", passage.evenementUuid());
            } catch (ServeurInjoignableException e) {
                log.info("Envoi interrompu, le serveur est de nouveau injoignable");
                return;
            } catch (ServeurException e) {
                log.error("Passage {} refusé par le serveur : {}", passage.evenementUuid(), e.getMessage());
            }
        }
        for (PointageHorsLigne pointage: fileAttente.listerPointages()) {
            try {
                client.envoyerPointageHorsLigne(pointage);
                fileAttente.supprimerPointage(pointage.evenementUuid());
                log.info("Pointage hors ligne transmis : {}", pointage.evenementUuid());
            } catch (ServeurInjoignableException e) {
                log.info("Envoi interrompu, le serveur est de nouveau injoignable");
                return;
            } catch (ServeurException e) {
                log.error("Pointage {} refusé par le serveur : {}", pointage.evenementUuid(), e.getMessage());
            }
        }
    }
}
