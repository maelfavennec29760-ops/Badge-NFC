package gateway;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Component
public class AffichageConsole implements Affichage {
    // Code ANSI : des séquences spéciales que le terminal interprète comme des couleurs
    private static final String RAZ = "\u001B[0m";
    private static final String GRAS = "\u001B[1m";
    private static final String VERT = "\u001B[32m";
    private static final String ROUGE = "\u001B[31m";
    private static final String JAUNE = "\u001B[33m";
    private static final String BLEU = "\u001B[34m";

    private static final int LARGEUR = 46;
    // Barre de progression de l'encodage : sa largeur, et la pause après chaque étape
    private static final int LARGEUR_BARRE = 20;
    private static final int PAUSE_ETAPE_MS = 150;
    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH:mm:ss");

    @Override
    public void autorise(String lieu, String salarie, String sens) {
        String detail = (sens == null) ? lieu : lieu + " - " + ("ENTREE".equals(sens) ? "ENTRÉE" : "SORTIE");
        bandeau(VERT, "ACCÈS AUTORISÉ", salarie, detail);
    }

    @Override
    public void refuse(String lieu, String salarie, String motif) {
        bandeau(ROUGE, "ACCÈS REFUSÉ", salarie != null ? salarie : "Badge inconnu", traduire(motif), lieu);
    }

    @Override
    public void serveurInjoignable(String lieu) {
        bandeau(JAUNE, "SERVEUR INJOIGNABLE", "Accès refusé par sécurité", lieu);
    }

    @Override
    public void pret(String lieu, String serveur, String lecteur) {
        System.out.println();
        System.out.println(GRAS + "  " + lieu + RAZ + "   |   Serveur : " + serveur + "   |   Lecteur : " + lecteur);
        System.out.println("  En attente de badge...");
    }

    @Override
    public void encodage(String salarie, String contenu) {
        bandeau(BLEU, "ENCODAGE D'UN BADGE");
        System.out.print("  Pour    : " + GRAS);
        ecrireLettreParLettre(salarie, 60);
        System.out.print("  Données : ");
        ecrireLettreParLettre(contenu, 25);
        System.out.println("  Posez une carte vierge sur le lecteur (30 s) ...");
    }

    @Override
    public void encodageReussi(String salarie) {
        bandeau(VERT, "BADGE ENCODÉ", salarie, "Vous pouvez retirer la carte");
    }

    @Override
    public void encodageEchoue(String raison) {
        bandeau(ROUGE, "ENCODAGE ÉCHOUÉ", raison);
    }

    @Override
    public void progression(String etape, int fait, int total) {
        int pleins = fait * LARGEUR_BARRE / total;
        int pourcent = fait * 100 / total;
        String barre = "█".repeat(pleins) + "░".repeat(LARGEUR_BARRE - pleins);
        // \r revient au début de la ligne : la barre se redessine au même endroit
        System.out.printf("\r  %-13s [%s] %3d %%   Ne retirez pas la carte", etape, barre, pourcent);
        System.out.flush();
        if (fait == total) {
            System.out.println(); // Terminé : on passe à la ligne suivante
        }
        try {
            Thread.sleep(PAUSE_ETAPE_MS); // Le temps de voir la barre avancer
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void etatServeur(boolean enLigne) {
        if(enLigne) {
            bandeau(VERT, "EN LIGNE", "Connecté au serveur");
        } else {
            bandeau(ROUGE, "HORS LIGNE", "Serveur injoignable", "Badge perdu ? Tapez E puis Entrée");
        }
    }

    // Le cadre coloré avec le titre centré, puis les détails et l'heure en dessous
    private void bandeau(String couleur, String titre, String... lignes) {
        String bord = "#".repeat(LARGEUR);
        StringBuilder texte = new StringBuilder("\n");
        texte.append(couleur).append(GRAS);
        texte.append(bord).append('\n');
        texte.append(ligneCentree("")).append(ligneCentree(titre)).append(ligneCentree(""));
        texte.append(bord).append(RAZ).append('\n');
        for (String ligne : lignes) {
            texte.append("  ").append(ligne).append('\n');
        }
        texte.append("  ").append(LocalTime.now().format(HEURE)).append('\n');
        System.out.print(texte);
    }

    private String ligneCentree(String contenu) {
        int espaces = LARGEUR - 4 - contenu.length();
        int gauche = espaces / 2;
        return "# " + " ".repeat(gauche) + contenu + " ".repeat(espaces - gauche) + " #\n";
    }

    // Les codes du serveur en phrases lisibles devant la porte
    private String traduire(String motif) {
        if (motif == null) {
            return "Motif inconnu";
        }
        return switch (motif) {
            case "SIGNATURE_INVALIDE" -> "Badge non reconnu";
            case "BADGE_INCONNU" -> "Badge inconnu";
            case "BADGE_BLOQUE" -> "Badge bloqué";
            case "CARTE_NON_CORRESPONDANTE" -> "Carte non conforme";
            case "UTILISATEUR_INACTIF" -> "Utilisateur inactif";
            case "ACCES_NON_AUTORISE" -> "Accès non autorisé à cette porte";
            case "FERMETURE_DIMANCHE" -> "Fermé le dimanche";
            default -> motif;
        };
    }

    // Ecrit un texte lettre par lettre, comme s'il écrivait en direct
    private void ecrireLettreParLettre(String texte, int pauseMs) {
        for (char c : texte.toCharArray()) {
            System.out.print(c);
            System.out.flush();
            try {
                Thread.sleep(pauseMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println(RAZ);
    }
}
