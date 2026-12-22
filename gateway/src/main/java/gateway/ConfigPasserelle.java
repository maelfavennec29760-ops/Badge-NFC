package gateway;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "passerelle")
public record ConfigPasserelle(String urlServeur, String cleApi, String cleHmac, String mode, String pin) {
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

    // Vrai si la saisie correspond au PIN. Sans PIN configuré, l'encodage manuel est interdit
    public boolean pinCorrect(String saisie) {
        if(pin == null || pin.isBlank()) return false;
        return MessageDigest.isEqual(
                saisie.getBytes(StandardCharsets.UTF_8),
                pin.getBytes(StandardCharsets.UTF_8)
        );
    }
}
