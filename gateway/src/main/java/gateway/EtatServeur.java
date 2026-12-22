package gateway;

import org.springframework.stereotype.Component;

// Retient si le serveur répond, et prévient l'écran seulement quand ça change
@Component
public class EtatServeur {
    private final Affichage affichage;
    private Boolean enLigne; // null = pas encore connu

    public EtatServeur(Affichage affichage) {
        this.affichage = affichage;
    }

    public synchronized void changer(boolean nouvelEtat) {
        if(enLigne != null && enLigne == nouvelEtat) {
            return; // Rien de nouveau : on n'affiche rien
        }
        enLigne = nouvelEtat;
        affichage.etatServeur(nouvelEtat);
    }

    // Vrai seulement si on SAIT que le serveur ne répond pas
    public synchronized boolean horsLigne() {
        return enLigne != null && !enLigne;
    }
}
