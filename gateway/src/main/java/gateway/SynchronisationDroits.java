package gateway;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SynchronisationDroits {
    private static final Logger log = LoggerFactory.getLogger(SynchronisationDroits.class);
    private final ClientServeur client;
    private final DroitsLocaux droitsLocaux;

    public SynchronisationDroits(ClientServeur client, DroitsLocaux droitsLocaux) {
        this.client = client;
        this.droitsLocaux = droitsLocaux;
    }

    // Copie complète : au démarrage, puis chaque nuit à 3h
    @Scheduled(cron = "0 0 3 * * *")
    public void synchroniser() {
        try {
            ExportDroitsResponse export = client.recupererDroits();
            droitsLocaux.remplacer(export.badges());
            log.info("Copie locale des droits à jour : {} badges", export.badges().size());
        } catch (Exception e) {
            log.warn("Copie des droits impossible, l'ancienne est conservé : {}", e.getMessage());
        }
    }
}
