package com.badgenfc.badge;

import com.badgenfc.error.ConflitException;
import com.badgenfc.error.RessourceIntrouvableException;
import com.badgenfc.gateway.FluxPasserelleService;
import com.badgenfc.user.Utilisateur;
import com.badgenfc.user.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class EncodageService {
    // Ce qu'on garde en attendant le retour de la passerelle
    public record DemandeEnAttente(UUID badgeUuid, Long utilisateurId) {}

    // Ce qu'on envoie à la passerelle
    public record DemandeEncodage(UUID badgeUuid, String contenu, String nomAffiche) {}

    // Id de la passerelle -> sa demande en cours
    private final Map<Long, DemandeEnAttente> enAttente = new ConcurrentHashMap<>();

    private final UtilisateurRepository utilisateurRepository;
    private final BadgeRepository badgeRepository;
    private final SignatureBadge signature;
    private final FluxPasserelleService fluxPasserelleService;

    public EncodageService(UtilisateurRepository utilisateurRepository, BadgeRepository badgeRepository, SignatureBadge signature, FluxPasserelleService fluxPasserelleService ) {
        this.utilisateurRepository = utilisateurRepository;
        this.badgeRepository = badgeRepository;
        this.signature = signature;
        this.fluxPasserelleService = fluxPasserelleService;
    }

    @Transactional(readOnly = true)
    public UUID demander(EncodageRequest requete) {
        Utilisateur utilisateur = utilisateurRepository.findById(requete.utilisateurId())
                .orElseThrow(() -> new RessourceIntrouvableException("Utilisateur " + requete.utilisateurId() + " introuvable"));
        if(badgeRepository.existsByUtilisateurIdAndStatut(requete.utilisateurId(), StatutBadge.ACTIF)) {
            throw new ConflitException("Ce salarié a déjà un badge actif : bloquez-le avant d'en encoder un nouveau");
        }
        UUID badgeUuid = UUID.randomUUID();
        String contenu = signature.signer(badgeUuid.toString());
        String nomAffiche = utilisateur.getPrenom() + " " + utilisateur.getNom();
        boolean envoye = fluxPasserelleService.envoyer(requete.passerelleId(), "encodage", new DemandeEncodage(badgeUuid, contenu, nomAffiche));
        if(!envoye) {
            throw new ConflitException("La passerelle " + requete.passerelleId() + " n'est pas connectée");
        }
        enAttente.put(requete.passerelleId(), new DemandeEnAttente(badgeUuid, requete.utilisateurId()));
        return badgeUuid;
    }
}
