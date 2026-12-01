package com.badgenfc.auth;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration
public class JwtConfig {
    // La clé secrète, construite une seule fois à partir de JWT_SECRET
    private final SecretKey cle;

    public JwtConfig(@Value("${app.jwt.secret}") String secret) {
        if(secret.length() < 32) {
            throw new IllegalStateException("JWT_SECRET doit faire aau moins 32 caractères");
        }
        this.cle = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    // Crée et signe les tokens (utilisé au login)
    @Bean
    public JwtEncoder JwtEncoder() {
        return new NimbusJwtEncoder(new ImmutableSecret<>(cle));
    }

    // Vérifie la signature et l'expiration des tokens (à chaque requête)
    @Bean
    public JwtDecoder JwtDecoder() {
        return NimbusJwtDecoder.withSecretKey(cle)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

}
