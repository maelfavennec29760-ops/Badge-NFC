package com.badgenfc.badge;

import com.badgenfc.access.DroitsModifies;
import com.badgenfc.error.ConflitException;
import com.badgenfc.error.RessourceIntrouvableException;
import com.badgenfc.user.UtilisateurRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BadgeService {
    private final BadgeRepository badgeRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ApplicationEventPublisher publisher;

    public BadgeService(BadgeRepository badgeRepository, UtilisateurRepository utilisateurRepository, ApplicationEventPublisher publisher) {
        this.badgeRepository = badgeRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.publisher = publisher;
    }

    // Liste les badges d'un utilisateur
    @Transactional(readOnly = true)
    public List<BadgeResponse> listerParUtilisateur(Long utilisateurId) {
        if(!utilisateurRepository.existsById(utilisateurId)) {
            throw new RessourceIntrouvableException("Utilisateur " + utilisateurId + " introuvable");
        }
        return badgeRepository.findByUtilisateurId(utilisateurId).stream()
                .map(BadgeResponse::depuis)
                .toList();
    }

    // Renvoie un badge par son id, ou une erreur 404
    @Transactional(readOnly = true)
    public BadgeResponse trouver(Long id) {
        return BadgeResponse.depuis(chercher(id));
    }

    // Bloque un badge (perdu, volé...) : il n'ouvrira plus aucune porte
    @Transactional
    public BadgeResponse bloquer(Long id, BlocageRequest requete) {
        Badge badge = chercher(id);
        if(badge.getStatut() == StatutBadge.BLOQUE) {
            throw new ConflitException("Le badge " + id + " est déjà bloqué");
        }
        badge.bloquer(requete.motif());
        publisher.publishEvent(new DroitsModifies());
        return BadgeResponse.depuis(badge);
    }

    // Débloque un badge, sauf si l'utilisateur a déjà un autre badge actif
    @Transactional
    public BadgeResponse debloquer(Long id) {
        Badge badge = chercher(id);
        if(badge.getStatut() == StatutBadge.ACTIF) {
            throw new ConflitException("Le badge " + id + " n'est pas bloqué");
        }
        Long utilisateurId = badge.getUtilisateur().getId();
        if(badgeRepository.existsByUtilisateurIdAndStatut(utilisateurId, StatutBadge.ACTIF)) {
            throw new ConflitException("Cet utilisateur a déjà un badge actif : bloquez-le avant de débloquer celui-ci");
        }
        badge.debloquer();
        publisher.publishEvent(new DroitsModifies());
        return BadgeResponse.depuis(badge);
    }

    // Méthode interne : trouve le badge ou lève une exception 404
    private Badge chercher(Long id) {
        return badgeRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Badge " + id + " introuvable"));
    }

}
