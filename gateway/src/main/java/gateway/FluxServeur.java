package gateway;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

@Component
public class FluxServeur {
    private static final Logger log = LoggerFactory.getLogger(FluxServeur.class);

    private final HttpClient http = HttpClient.newHttpClient();
    private final JsonMapper json;
    private final ConfigPasserelle config;
    private final SynchronisationDroits synchronisationDroits;
    private final EtatServeur etat;
    private final RenvoiPassage renvoi;

    // La boîte aux lettres : la dernière demande reçue, ou null
    private final AtomicReference<DemandeEncodage> demande = new AtomicReference<>();

    public FluxServeur(JsonMapper json, ConfigPasserelle config, SynchronisationDroits synchronisationDroits, EtatServeur etat, RenvoiPassage renvoi) {
        this.json = json;
        this.config = config;
        this.synchronisationDroits = synchronisationDroits;
        this.etat = etat;
        this.renvoi = renvoi;
    }

    // Lance l'écoute dans un thread à part, qui se reconnecte tout seul
    public void demarrer() {
        Thread ecoute = new Thread(this::ecouterEnBoucle, "flux-serveur");
        ecoute.setDaemon(true); // S'arrête avec le programme
        ecoute.start();
    }

    // Appelé par la boucle principale : prend la demande et vide la boîte
    public DemandeEncodage prendreDemande() {
        return demande.getAndSet(null);
    }

    private void ecouterEnBoucle() {
        while (true) {
            try {
                ecouter();
            } catch (IOException | UncheckedIOException e) {
                log.info("Flux du serveur coupé ({}). Reconnexion dans 5 secondes...", e.getClass().getSimpleName());
                etat.changer(false);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    // Reste connecté et lit le flux ligne par ligne
    private void ecouter() throws IOException, InterruptedException {
        HttpRequest requete = HttpRequest.newBuilder(URI.create(config.urlServeur() + "/api/gateway/flux"))
                .header("X-API-Key", config.cleApi())
                .header("Accept", "text/event-stream")
                .GET()
                .build();
        HttpResponse<Stream<String>> reponse = http.send(requete, HttpResponse.BodyHandlers.ofLines());
        if (reponse.statusCode() != 200) {
            throw new IOException("HTTP " + reponse.statusCode());
        }
        log.info("Abonné au flux du serveur");
        etat.changer(true);
        renvoi.renvoyer();
        synchronisationDroits.synchroniser();
        String type = null;
        Iterator<String> lignes = reponse.body().iterator();
        while (lignes.hasNext()) {
            String ligne = lignes.next();
            if (ligne.startsWith("event:")) {
                type = ligne.substring(6).trim();
            } else if (ligne.startsWith("data:") && "encodage".equals(type)) {
                String texte = ligne.substring(5).trim();
                DemandeEncodage recue = json.readValue(texte, DemandeEncodage.class);
                demande.set(recue);
                log.info("Demande d'encodage reçue pour {} (badge {})", recue.nomAffiche(), recue.badgeUuid());
            } else if (ligne.startsWith("data:") && "droits".equals(type)) {
                log.info("Droits modifiés sur le serveur");
                synchronisationDroits.synchroniser();
            }
        }
        throw new IOException("Fin du flux");
    }

}
