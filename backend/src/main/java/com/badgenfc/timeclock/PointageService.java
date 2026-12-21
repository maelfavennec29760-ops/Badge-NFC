package com.badgenfc.timeclock;

import com.badgenfc.access.DecisionAcces;
import com.badgenfc.access.DecisionAccesService;
import com.badgenfc.access.ResultatAcces;
import com.badgenfc.badge.Badge;
import com.badgenfc.badge.BadgeRepository;
import com.badgenfc.error.RessourceIntrouvableException;
import com.badgenfc.gateway.Passerelle;
import com.badgenfc.user.Utilisateur;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

@Service
public class PointageService {
    private final PointageRepository pointageRepository;
    private final DecisionAccesService decisionAccesService;
    private final Duration delaiAntiDouble;
    private final Duration seuilOubli;
    private final ApplicationEventPublisher publisher;
    private final BadgeRepository badgeRepository;

    public PointageService(
            PointageRepository pointageRepository,
            DecisionAccesService decisionAccesService,
            @Value("${app.pointage.delai-anti-double}") Duration delaiAntiDouble,
            @Value("${app.pointage.seuil-oubli}") Duration seuilOubli,
            ApplicationEventPublisher publisher,
            BadgeRepository badgeRepository
    ) {
        this.pointageRepository = pointageRepository;
        this.decisionAccesService = decisionAccesService;
        this.delaiAntiDouble = delaiAntiDouble;
        this.seuilOubli = seuilOubli;
        this.publisher = publisher;
        this.badgeRepository = badgeRepository;
    }

    // Traite un badge présenté à la pointeuse
    @Transactional
    public PointageResponse pointer(PointageRequest requete, Passerelle passerelle) {
        // 1 - Doublon réseau : la pointeuse renvoie un pointage déjà reçu -> même réponse
        Optional<Pointage> dejaRecu = pointageRepository.findByEvenementUuid(requete.evenementUuid());
        if (dejaRecu.isPresent()) {
            Pointage pointageExistant = dejaRecu.get();
            return new PointageResponse(ResultatAcces.AUTORISE, pointageExistant.getSens(), nomComplet(pointageExistant.getUtilisateur()), null);
        }
        // 2 - Qui badge ? (contrôle 1 à 5, communs avec les portes)
        DecisionAcces identification = decisionAccesService.identifier(requete.contenuBadge(), requete.uidCarte());
        if (identification.resultat() == ResultatAcces.REFUSE) {
            return new PointageResponse(ResultatAcces.REFUSE, null, nomComplet(identification.utilisateur()), identification.motif());
        }
        Utilisateur utilisateur = identification.utilisateur();
        // 3 - Son dernier pointage
        Optional<Pointage> dernier = pointageRepository.findFirstByUtilisateurIdOrderByHorodatageDesc(utilisateur.getId());
        // 4 - Anti-double passage : rebadge dans le délai -> ignoré, on redonne le sens du pointage précédent
        if (dernier.isPresent() && estTropProche(dernier.get(), requete.horodatage())) {
            return new PointageResponse(ResultatAcces.AUTORISE, dernier.get().getSens(), nomComplet(utilisateur), null);
        }
        // 5 - Entrée ou sortie ?
        SensPointage sens = deduireSens(dernier, requete.horodatage());
        // 6 - Enregistrement (horsLigne = false : pointage en direct)
        pointageRepository.save(new Pointage(requete.evenementUuid(), requete.horodatage(), sens, false, utilisateur, passerelle));
        publisher.publishEvent(new PointageEvenement(
                requete.evenementUuid(),
                requete.horodatage(),
                utilisateur.getPrenom() + " " + utilisateur.getNom(),
                sens,
                passerelle.getNom()
        ));
        return new PointageResponse(ResultatAcces.AUTORISE, sens, nomComplet(utilisateur), null);
    }

    // Enregistre un pointage fait pendant une panne : le sens est calculé d'après son heure réelle
    @Transactional
    public void enregistrerHorsLigne(PointageHorsLigneRequest requete, Passerelle passerelle) {
        Optional<Pointage> dejaRecu = pointageRepository.findByEvenementUuid(requete.evenementUuid());
        if (dejaRecu.isPresent()) return;
        // Le salarié, retrouvé grâce à son badge
        Utilisateur utilisateur = badgeRepository.findByBadgeUuid(requete.badgeUuid())
                .map(Badge::getUtilisateur)
                .orElseThrow(() -> new RessourceIntrouvableException("Badge introuvable : " + requete.badgeUuid()));
        // Son dernier pointage AVANT celui-ci
        Optional<Pointage> dernier = pointageRepository.findFirstByUtilisateurIdAndHorodatageBeforeOrderByHorodatageDesc(utilisateur.getId(), requete.horodatage());
        if (dernier.isPresent() && estTropProche(dernier.get(), requete.horodatage())) return;
        SensPointage sens = deduireSens(dernier, requete.horodatage());
        pointageRepository.save(new Pointage(requete.evenementUuid(), requete.horodatage(), sens, true, utilisateur, passerelle));
    }

    // Méthode interne

    // Vrai si ce badge arrive moins de "delaiAntiDouble" après le précédent
    private boolean estTropProche(Pointage precedent, Instant horodatage) {
        Duration ecart = Duration.between(precedent.getHorodatage(), horodatage);
        return ecart.compareTo(delaiAntiDouble) < 0;
    }

    // Aucun pointage, ou dernier = sortie -> ENTREE
    // Dernier = entrée, il y a moins que le seuil -> SORTIE
    // Dernier = entrée, il y a plus que le seuil -> ENTREE (sortie oubliée)
    private SensPointage deduireSens(Optional<Pointage> dernier, Instant horodatage) {
        if (dernier.isEmpty() || dernier.get().getSens() == SensPointage.SORTIE) {
            return SensPointage.ENTREE;
        }
        Duration depuisEntree = Duration.between(dernier.get().getHorodatage(), horodatage);
        if (depuisEntree.compareTo(seuilOubli) > 0) {
            return SensPointage.ENTREE;
        }
        return SensPointage.SORTIE;
    }

    private static String nomComplet(Utilisateur utilisateur) {
        return utilisateur == null ? null : utilisateur.getPrenom() + " " + utilisateur.getNom();
    }
}
