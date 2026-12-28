package gateway;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Component
public class DecisionLocale {
    private final SignatureBadge signature;
    private final DroitsLocaux droitsLocaux;
    private final Clock horloge;

    public DecisionLocale(SignatureBadge signature, DroitsLocaux droitsLocaux, Clock horloge){
        this.signature = signature;
        this.droitsLocaux = droitsLocaux;
        this.horloge = horloge;
    }

    public ReponseServeur decider(String contenuBadge, String uidCarte, Integer numeroPorte) {
        Optional<String> identifiant = signature.verifier(contenuBadge);
        if (identifiant.isEmpty()) {
            return refus("SIGNATURE_INVALIDE", null);
        }
        // 2 - Badge dans la copie locale ? L'identifiant doit d'abord être un UUID valide
        UUID badgeUuid;
        try {
            badgeUuid = UUID.fromString(identifiant.get());
        } catch (IllegalArgumentException e) {
            return refus("BADGE_INCONNU", null);
        }
        Optional<DroitBadge> trouve = droitsLocaux.trouver(badgeUuid);
        if(trouve.isEmpty()) {
            return refus("BADGE_INCONNU", null);
        }
        DroitBadge droit = trouve.get();
        // 3 - Badge bloqué ?
        if(droit.bloque()) {
            return refus("BADGE_BLOQUE", droit.salarie());
        }
        //4 - Le salarié à t'il la bonne carte ? sinon "CARTE_NON_CORRESPONDANTE"
        if(!uidCarte.equalsIgnoreCase(droit.uidCarte())) {
            return refus("CARTE_NON_CORRESPONDANTE", droit.salarie());
        }
        // 5 - Salarié actif ? sinon "UTILISATEUR_INACTIF"
        if(!droit.actif()) {
            return refus("UTILISATEUR_INACTIF", droit.salarie());
        }
        // 5B - Pointeuse : pas de porte à vérfier, le salarié est reconnu
        if(numeroPorte == null) {
            return new ReponseServeur("AUTORISE", null, droit.salarie(), null);
        }
        // 6 - Le salarié a t-il a cette porte ? sinon "ACCES_NON_AUTORISE"
        if(droit.portes() == null || !droit.portes().contains(numeroPorte)) {
            return refus("ACCES_NON_AUTORISE", droit.salarie());
        }
        //7 - Accès le dimanche ? sinon "FERMETURE_DIMANCHE"
        boolean dimanche = LocalDate.now(horloge).getDayOfWeek() == DayOfWeek.SUNDAY;
        if(dimanche && !droit.accesDimanche()) {
            return refus("FERMETURE_DIMANCHE", droit.salarie());
        }
        return new ReponseServeur("AUTORISE", null, droit.salarie(), null);
    }

    // Methode interne
    private ReponseServeur refus(String motif, String salarie) {
        return new ReponseServeur("REFUSE", null, salarie, motif);
    }
}
