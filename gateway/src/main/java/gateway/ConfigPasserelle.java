package gateway;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "passerelle")
public record ConfigPasserelle(String urlServeur, String cleApi, String cleHmac, String mode) {
    // Liste les réglages obligatoire qui sont vides
    public List<String> manquants() {
        List<String> manquants = new ArrayList<>();
        if (urlServeur == null || urlServeur.isBlank()) manquants.add("PASSERELLE_URL_SERVEUR");
        if (cleApi == null || cleApi.isBlank()) manquants.add("PASSERELLE_CLE_API");
        if (cleHmac == null || cleHmac.isBlank()) manquants.add("BADGE_SECRET");
        return manquants;
    }

    public boolean modeImpose() {
        return mode != null && !mode.isBlank();
    }
}
