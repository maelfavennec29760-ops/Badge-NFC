package com.badgenfc.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class TokenService {
    private final JwtEncoder encodeur;
    private final long dureeMinutes;

    // Spring injecte l'encodeur de JwtConfig et la durée du application.yaml
    public TokenService(JwtEncoder encodeur, @Value("${app.jwt.duree-minutes}") long dureeMinutes) {
        this.encodeur = encodeur;
        this.dureeMinutes = dureeMinutes;
    }

    // Fabrique un token signé pour l'admin qui vient de se connecter
    public String generer(String identifiant) {
        Instant maintenant = Instant.now();

        // Le contenu du token (lisible par tous, mais infalsifiable)
        JwtClaimsSet contenu = JwtClaimsSet.builder()
                .issuer("badge_nfc")
                .issuedAt(maintenant)
                .expiresAt(maintenant.plus(dureeMinutes, ChronoUnit.MINUTES))
                .subject(identifiant)
                .build();

        // L'algorithme de signature : HS256, comme le décodeur
        JwsHeader entete = JwsHeader.with(MacAlgorithm.HS256).build();

        return encodeur.encode(JwtEncoderParameters.from(entete, contenu)).getTokenValue();
    }
}
