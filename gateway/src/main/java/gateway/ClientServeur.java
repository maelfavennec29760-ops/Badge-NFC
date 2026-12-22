package gateway;

import gateway.ConfigPasserelle;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Component
public class ClientServeur {
    // Au-delà de 3s sans réponse, on considère le serveur comme injoignable
    private static final Duration DELAI = Duration.ofSeconds(3);

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(DELAI).build();
    private final JsonMapper json;
    private final ConfigPasserelle config;

    public ClientServeur(JsonMapper json, ConfigPasserelle config) {
        this.json = json;
        this.config = config;
    }

    public ReponseServeur envoyerPassage(DemandePassage demande) throws ServeurException {
        return envoyer("/api/gateway/passages", demande);
    }

    public ReponseServeur envoyerPointage(DemandePointage demande) throws ServeurException {
        return envoyer("/api/gateway/pointages", demande);
    }

    public void envoyerResultat(ResultatEncodage resultat) throws ServeurException {
        HttpRequest requete = HttpRequest.newBuilder(URI.create(config.urlServeur() + "/api/gateway/encodages"))
                .timeout(DELAI)
                .header("Content-Type", "application/json")
                .header("X-API-Key", config.cleApi())
                .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(resultat)))
                .build();
        HttpResponse<String> reponse;
        try {
            reponse = http.send(requete, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new ServeurException("Serveur injoignable (" + e.getClass().getSimpleName() + ")", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServeurException("Envoi interrompu", e);
        }
        if (reponse.statusCode() != 204) {
            throw new ServeurException("Réponse inattendue du serveur : HTTP " + reponse.statusCode() + " " + reponse.body());
        }
    }

    public ExportDroitsResponse recupererDroits() throws ServeurException {
        HttpRequest requete = HttpRequest.newBuilder(URI.create(config.urlServeur() + "/api/gateway/droits"))
                .timeout(DELAI)
                .header("X-API-Key", config.cleApi())
                .GET()
                .build();
        HttpResponse<String> reponse;
        try {
            reponse = http.send(requete, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new ServeurException("Serveur injoignable (" + e.getClass().getSimpleName() + ")", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServeurException("Récupération interrompu", e);
        }
        if (reponse.statusCode() != 200) {
            throw new ServeurException("Réponse inattendue du serveur : HTTP " + reponse.statusCode());
        }
        return json.readValue(reponse.body(), ExportDroitsResponse.class);
    }

    public void envoyerPassageHorsLigne(PassageHorsLigne passage) throws ServeurException {
        deposer("/api/gateway/passages/hors-ligne", passage);
    }

    public void envoyerPointageHorsLigne(PointageHorsLigne pointage) throws ServeurException {
        deposer("/api/gateway/pointages/hors-ligne", pointage);
    }

    public void envoyerEncodageHorsLigne(EncodageHorsLigne encodage) throws ServeurException {
        deposer("/api/gateway/encodages/hors-ligne", encodage);
    }

    // Méthodes internes

    private ReponseServeur envoyer(String chemin, Object demande) throws ServeurException {
        HttpRequest requete = HttpRequest.newBuilder(URI.create(config.urlServeur() + chemin))
                .timeout(DELAI)
                .header("Content-Type", "application/json")
                .header("X-API-Key", config.cleApi())
                .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(demande)))
                .build();
        HttpResponse<String> reponse;
        try {
            reponse = http.send(requete, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new ServeurInjoignableException("Serveur injoignable (" + e.getClass().getSimpleName() + ")", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServeurException("Envoi interrompu", e);
        }
        if (reponse.statusCode() >= 500) {
            throw new ServeurInjoignableException("Serveur en panne : HTTP " + reponse.statusCode());
        }
        if (reponse.statusCode() != 200) {
            throw new ServeurException("Réponse inattendue du serveur : HTTP " + reponse.statusCode());
        }
        return json.readValue(reponse.body(), ReponseServeur.class);
    }

    // Envoie un passage ou un pointage hors ligne. Aucune exception = le serveur l'a bien reçu
    private void deposer(String chemin, Object contenu) throws ServeurException {
        HttpRequest requete = HttpRequest.newBuilder(URI.create(config.urlServeur() + chemin))
                .timeout(DELAI)
                .header("Content-Type", "application/json")
                .header("X-API-Key", config.cleApi())
                .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(contenu)))
                .build();
        HttpResponse<String> reponse;
        try {
            reponse = http.send(requete, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new ServeurInjoignableException("Serveur injoignable (" + e.getClass().getSimpleName() + ")", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServeurException("Envoi interrompu", e);
        }
        if (reponse.statusCode() >= 500) {
            throw new ServeurInjoignableException("Serveur en panne : HTTP " + reponse.statusCode());
        }
        if (reponse.statusCode() != 204) {
            throw new ServeurException("Réponse inattendue du serveur : HTTP " + reponse.statusCode());
        }
    }

}
