package com.badgenfc.badge;

import com.badgenfc.access.DroitsModifies;
import com.badgenfc.error.ConflitException;
import com.badgenfc.error.RessourceIntrouvableException;
import com.badgenfc.gateway.FluxPasserelleService;
import com.badgenfc.user.Utilisateur;
import com.badgenfc.user.UtilisateurRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;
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
    private final ApplicationEventPublisher publisher;

    public EncodageService(UtilisateurRepository utilisateurRepository, BadgeRepository badgeRepository, SignatureBadge signature, FluxPasserelleService fluxPasserelleService, ApplicationEventPublisher publisher ) {
        this.utilisateurRepository = utilisateurRepository;
        this.badgeRepository = badgeRepository;
        this.signature = signature;
        this.fluxPasserelleService = fluxPasserelleService;
        this.publisher = publisher;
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

    @Transactional
    public void terminer(Long passerelleId, EncodageResultatRequest resultat) {
        DemandeEnAttente demande = enAttente.get(passerelleId);
        if(demande == null || !demande.badgeUuid().equals(resultat.badgeUuid())) {
            throw new RessourceIntrouvableException("Aucune demande d'encodage en attente pour ce badge");
        }
        enAttente.remove(passerelleId, demande);
        Utilisateur utilisateur = utilisateurRepository.findById(demande.utilisateurId())
                .orElseThrow(() -> new RessourceIntrouvableException("Utilisateur" + demande.utilisateurId() + " introuvable"));
        String salarie = utilisateur.getPrenom() + " " + utilisateur.getNom();
        if(resultat.reussi()) {
            if(badgeRepository.existsByUidCarteAndStatut(resultat.uidCarte(), StatutBadge.ACTIF)) {
                throw new ConflitException("Cette carte est déjà le badge actif d'un autre salarié");
            }
            badgeRepository.save(new Badge(resultat.badgeUuid(), resultat.uidCarte(), utilisateur));
            publisher.publishEvent(new DroitsModifies());
        }
        publisher.publishEvent(new EncodageEvenement(
                demande.badgeUuid(),
                resultat.reussi(),
                salarie,
                resultat.raison()
        ));
    }

    // Enregistre un badge encodé pendant une panne : bloque l'ancien, crée le nouveau
    @Transactional
    public void enregistrerHorsLigne(EncodageHorsLigneRequest requete) {
        if (badgeRepository.findByBadgeUuid(requete.badgeUuid()).isPresent()) return;
        Badge ancien = badgeRepository.findByBadgeUuid(requete.ancienBadgeUuid())
                .orElseThrow(() -> new RessourceIntrouvableException("Badge introuvable : " + requete.ancienBadgeUuid()));
        if (ancien.getStatut() == StatutBadge.ACTIF) {
            ancien.bloquer(MotifBlocage.PERDU);
            badgeRepository.flush();
        }
        Utilisateur utilisateur = ancien.getUtilisateur();
        if (badgeRepository.existsByUtilisateurIdAndStatut(utilisateur.getId(), StatutBadge.ACTIF)) {
            throw new ConflitException("Ce salarié a reçu un autre badge pendant la panne");
        }
        if (badgeRepository.existsByUidCarteAndStatut(requete.uidCarte(), StatutBadge.ACTIF)) {
            throw new ConflitException("Cette carte est déjà le badge actif d'un autre salarié");
        }
        badgeRepository.save(new Badge(requete.badgeUuid(), requete.uidCarte(), utilisateur));
        publisher.publishEvent(new DroitsModifies());
    }
}
