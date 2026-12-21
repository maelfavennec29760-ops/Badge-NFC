package com.badgenfc.access;

import com.badgenfc.badge.Badge;
import com.badgenfc.badge.BadgeRepository;
import com.badgenfc.door.Porte;
import com.badgenfc.door.PorteRepository;
import com.badgenfc.error.RessourceIntrouvableException;
import com.badgenfc.gateway.Passerelle;
import com.badgenfc.user.Utilisateur;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class PassageService {
    private final JournalAccesRepository journalAccesRepository;
    private final PorteRepository porteRepository;
    private final DecisionAccesService decisionAccesService;
    private final ApplicationEventPublisher publisher;
    private final BadgeRepository badgeRepository;

    public PassageService(JournalAccesRepository journalAccesRepository, PorteRepository porteRepository, DecisionAccesService decisionAccesService, ApplicationEventPublisher publisher, BadgeRepository badgeRepository) {
        this.journalAccesRepository = journalAccesRepository;
        this.porteRepository = porteRepository;
        this.decisionAccesService = decisionAccesService;
        this.publisher = publisher;
        this.badgeRepository = badgeRepository;
    }

    // Traite un passage de badge envoyé par une passerelle, en ligne
    @Transactional
    public PassageResponse enregistrer(PassageRequest requete, Passerelle passerelle) {
        // 1 - Doublon : la passerelle renvoie un passage déjà reçu -> même réponse, rien de nouveau en base
        Optional<JournalAcces> dejaRecu = journalAccesRepository.findByEvenementUuid(requete.evenementUuid());
        if (dejaRecu.isPresent()) {
            JournalAcces ligneExistante = dejaRecu.get();
            return new PassageResponse(ligneExistante.getResultat(),
                    nomComplet(ligneExistante.getUtilisateur()),
                    ligneExistante.getMotif());
        }
        // 2 - La porte où est installée la passerelle
        Porte porte = porteRepository.findByNumero(requete.numeroPorte())
                .orElseThrow(() -> new RessourceIntrouvableException("Porte introuvable : " + requete.numeroPorte()));
        // 3 - La décision
        DecisionAcces decision = decisionAccesService.decider(requete.contenuBadge(), requete.uidCarte(), porte);
        // 4 - Le journal : on enregistre TOUT, refus compris (horsLigne = false : passage en direct)
        JournalAcces ligne;
        if (decision.resultat() == ResultatAcces.AUTORISE) {
            ligne = JournalAcces.autorise(requete.evenementUuid(), requete.horodatage(), requete.uidCarte(), false, porte, decision.utilisateur(), passerelle);
        } else {
            ligne = JournalAcces.refuse(requete.evenementUuid(), requete.horodatage(), requete.uidCarte(), decision.motif(), false, porte, decision.utilisateur(), passerelle);
        }
        journalAccesRepository.save(ligne);
        publisher.publishEvent(new PassageEvenement(
                requete.evenementUuid(),
                requete.horodatage(),
                decision.utilisateur() != null
                        ? decision.utilisateur().getPrenom() + " " + decision.utilisateur().getNom()
                        : "Badge inconnu",
                porte.getNom(),
                porte.getSvgId(),
                decision.resultat(),
                decision.motif() != null ? decision.motif().toString() : null
        ));
        return new PassageResponse(decision.resultat(), nomComplet(decision.utilisateur()), decision.motif());
    }

    // Enregistre un passage décidé hors ligne : on ne rejuge pas, on note ce qu'il c'est passé
    @Transactional
    public void enregistrerHorsLigne(PassageHorsLigneRequest requete, Passerelle passerelle) {
        // 1 - Déjà reçu ? return
        Optional<JournalAcces> dejaRecu = journalAccesRepository.findByEvenementUuid(requete.evenementUuid());
        if (dejaRecu.isPresent()) return;
        // 2 - La porte
        Porte porte = porteRepository.findByNumero(requete.numeroPorte())
                .orElseThrow(() -> new RessourceIntrouvableException("Porte introuvable : " + requete.numeroPorte()));
        // 3 - Le salarié, ou null si la carte est inconnue
        Utilisateur utilisateur = requete.badgeUuid() == null ? null
                : badgeRepository.findByBadgeUuid(requete.badgeUuid())
                .map(Badge::getUtilisateur).orElse(null);
        // 4 - Le journal, avec hors ligne true
        JournalAcces ligne;
        if (requete.resultat() == ResultatAcces.AUTORISE) {
            ligne = JournalAcces.autorise(requete.evenementUuid(), requete.horodatage(), requete.uidCarte(), true, porte, utilisateur, passerelle);
        } else {
            ligne = JournalAcces.refuse(requete.evenementUuid(), requete.horodatage(), requete.uidCarte(), requete.motif(), true, porte, utilisateur, passerelle);
        }
        journalAccesRepository.save(ligne);
    }

    // Méthodes internes

    // "Prénom Nom", ou null si on ne sait pas qui a badgé
    private static String nomComplet(Utilisateur utilisateur) {
        return utilisateur == null ? null : utilisateur.getPrenom() + " " + utilisateur.getNom();
    }
}
