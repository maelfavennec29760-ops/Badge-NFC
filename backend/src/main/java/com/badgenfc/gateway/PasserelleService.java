package com.badgenfc.gateway;

import com.badgenfc.error.ConflitException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;

@Service
public class PasserelleService {
    // Générateur aléatoire adapté aux secrets (imprévisible)
    private static final SecureRandom ALEATOIRE = new SecureRandom();
    private final PasserelleRepository repository;
    private final FluxPasserelleService fluxPasserelleService;

    public PasserelleService(PasserelleRepository repository, FluxPasserelleService fluxPasserelleService) {
        this.repository = repository;
        this.fluxPasserelleService = fluxPasserelleService;
    }

    // Crée une passerelle et renvoie sa clé en claire, pour la seule et unique fois
    @Transactional
    public PasserelleCreeeResponse creer(String nom) {
        if (repository.existsByNom(nom)) {
            throw new ConflitException("Une passerelle porte déjà ce nom : " + nom);
        }
        String cle = genererCle();
        Passerelle passerelle = repository.save(new Passerelle(nom, hacher(cle)));
        return new PasserelleCreeeResponse(passerelle.getId(), passerelle.getNom(), cle);
    }

    // Les passerelles qui écoutent le serveur en ce moment
    @Transactional(readOnly = true)
    public List<PasserelleResponse> listerConnectees() {
        return repository.findAllById(fluxPasserelleService.idsConnectees()).stream()
                .map(p -> new PasserelleResponse(p.getId(), p.getNom()))
                .toList();
    }

    // Retrouve la passerelle active qui correspond à une clé reçue
    public Optional<Passerelle> trouverParCle(String cle) {
        return repository.findByCleApiHashAndActifTrue(hacher(cle));
    }

    // 32 octets aléatoire (256 bits), encodés en texte utilisable dans un en-tête HTTP
    static String genererCle() {
        byte[] octets = new byte[32];
        ALEATOIRE.nextBytes(octets);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(octets);
    }

    // Hachage SHA-256 de la clé, en hexadécimal (64 caractères)
    static String hacher(String cle) {
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            byte[] empreinte = sha256.digest(cle.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(empreinte);
        } catch (NoSuchAlgorithmException e) {
            // N'arrive jamais : tout JDK fournit SHA-256
            throw new IllegalStateException("SHA-256 indisponible", e);
        }
    }
}
