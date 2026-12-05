package com.badgenfc.access;

import com.badgenfc.badge.Badge;
import com.badgenfc.badge.BadgeRepository;
import com.badgenfc.badge.SignatureBadge;
import com.badgenfc.badge.StatutBadge;
import com.badgenfc.door.Porte;
import com.badgenfc.user.Utilisateur;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Service
public class DecisionAccesService {
    private final SignatureBadge signature;
    private final BadgeRepository badgeRepository;
    private final Clock horloge;

    public DecisionAccesService(SignatureBadge signature, BadgeRepository badgeRepository, Clock horloge) {
        this.signature = signature;
        this.badgeRepository = badgeRepository;
        this.horloge = horloge;
    }

    // Décide si le badge présenté peut ouvrir la porte, maintenant.
    // @param contenuBadge | Le texte lu sur la carte "uuid.signature"
    // @param uidCarte | l'UID de la puce, lu par le lecteur
    // @param porte | la porte devant laquelle le badge est présenté

    @Transactional(readOnly = true)
    public DecisionAcces identifier(String contenuBadge, String uidCarte) {
        // 1 - Signature : vérifiée en mémoire, avant toute requête SQL
        Optional<String> identifiant = signature.verifier(contenuBadge);
        if (identifiant.isEmpty()) {
            return DecisionAcces.refuse(MotifRefus.SIGNATURE_INVALIDE, null);
        }
        // 2 - Badge connu ? l'identifiant doit d'abord être un UUID valide
        UUID badgeUuid;
        try {
            badgeUuid = UUID.fromString(identifiant.get());
        } catch (IllegalArgumentException e) {
            return DecisionAcces.refuse(MotifRefus.BADGE_INCONNU, null);
        }
        Optional<Badge> badgeTrouve = badgeRepository.findByBadgeUuid(badgeUuid);
        if (badgeTrouve.isEmpty()) {
            return DecisionAcces.refuse(MotifRefus.BADGE_INCONNU, null);
        }
        Badge badge = badgeTrouve.get();
        Utilisateur utilisateur = badge.getUtilisateur();
        // 3 - Badge bloqué ?
        if (badge.getStatut() == StatutBadge.BLOQUE) {
            return DecisionAcces.refuse(MotifRefus.BADGE_BLOQUE, utilisateur);
        }
        // 4 - Bonne puce ? Sinon, le contenu a été copier sur une autre carte
        if (!badge.getUidCarte().equalsIgnoreCase(uidCarte)) {
            return DecisionAcces.refuse(MotifRefus.CARTE_NON_CORRESPONDANTE, utilisateur);
        }
        // 5 - Utilisateur encore actif ?
        if (!utilisateur.isActif()) {
            return DecisionAcces.refuse(MotifRefus.UTILISATEUR_INACTIF, utilisateur);
        }
        return DecisionAcces.autorise(utilisateur);
    }

    @Transactional(readOnly = true)
    public DecisionAcces decider(String contenuBadge, String uidCarte, Porte porte) {
        // Contrôle 1 à 5 : qui se trouve devant la porte ?
        DecisionAcces identification = identifier(contenuBadge, uidCarte);
        if (identification.resultat() == ResultatAcces.REFUSE) {
            return identification;
        }
        Utilisateur utilisateur = identification.utilisateur();
        // 6 - Droit sur cette porte ?
        if (!aLeDroit(utilisateur, porte)) {
            return DecisionAcces.refuse(MotifRefus.ACCES_NON_AUTORISE, utilisateur);
        }
        // 7 - Fermeture du dimanche, sauf rôles autorisés
        if (estDimanche() && !utilisateur.getRole().isAccesDimanche()) {
            return DecisionAcces.refuse(MotifRefus.FERMETURE_DIMANCHE, utilisateur);
        }
        return DecisionAcces.autorise(utilisateur);
    }

    // Droit par le rôle (la zone de la porte est dans ses zones) ou par une exception individuelle
    private boolean aLeDroit(Utilisateur utilisateur, Porte porte) {
        Long zoneId = porte.getZone().getId();
        boolean parLeRole = utilisateur.getRole().getZones().stream()
                .anyMatch(zone -> zone.getId().equals(zoneId));
        boolean parException = utilisateur.getPortesEnException().stream()
                .anyMatch(exception -> exception.getId().equals(porte.getId()));
        return parLeRole || parException;
    }

    private boolean estDimanche() {
        return LocalDate.now(horloge).getDayOfWeek() == DayOfWeek.SUNDAY;
    }

}