package com.badgenfc.badge;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;
import java.util.Optional;

@Component
public class SignatureBadge {
    private static final String ALGORITHME = "HmacSHA256";
    // On garde les 16 octets de signature sur 32, pour que le contenu reste court sur la carte
    private static final int TAILLE_SIGNATURE = 16;
    private final SecretKeySpec cle;

    // Lit app.badge.secret dans application.yaml
    public SignatureBadge(@Value("${app.badge.secret}") String secret) {
        this.cle = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), ALGORITHME);
    }

    // Produit le texte à écrire sur la carte : "identifiant.signature"
    public String signer(String identifiant) {
        String signature = calculerSignature(identifiant);
        return identifiant + "." + signature;
    }

    // Vérifie le contenu lu sur une carte
    // Renvoie l'identifiant si la signature est bonne, ou un Optional vide si la carte est fausse
    public Optional<String> verifier(String contenuCarte) {
        if(contenuCarte == null) {
            return Optional.empty();
        }
        int point = contenuCarte.lastIndexOf('.');
        if(point <= 0) {
            return Optional.empty();
        }
        // On découpe "ABC123.k9xf2mQ" en deux morceaux
        String identifiant = contenuCarte.substring(0, point);
        String signatureLue = contenuCarte.substring(point + 1);

        String signatureAttendue = calculerSignature(identifiant);

        // Comparaison en temps constant
        boolean valide = MessageDigest.isEqual(
                signatureAttendue.getBytes(StandardCharsets.UTF_8),
                signatureLue.getBytes(StandardCharsets.UTF_8)
        );
        if(valide) {
            return Optional.of(identifiant);
        } else {
            return Optional.empty();
        }
    }

    // Calcule la signature HMAC d'un identifiant, encodée en texte
    private String calculerSignature(String identifiant) {
        try {
            Mac mac = Mac.getInstance(ALGORITHME);
            mac.init(cle);
            byte[] hmac = mac.doFinal(identifiant.getBytes(StandardCharsets.UTF_8));
            byte[] tronque = Arrays.copyOf(hmac, TAILLE_SIGNATURE);
            return Base64.getUrlEncoder().withoutPadding().encodeToString(tronque);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Impossible de calculer la signature du badge", e);
        }
    }
}
