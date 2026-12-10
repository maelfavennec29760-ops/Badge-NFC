package gateway;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Component
public class AffichageConsole implements Affichage{
    // Code ANSI : des séquences spéciales que le terminal interprète comme des couleurs
    private static final String RAZ = "\u001B[0m";
    private static final String GRAS = "\u001B[1m";
    private static final String VERT = "\u001B[32m";
    private static final String ROUGE = "\u001B[31m";
    private static final String JAUNE = "\u001B[33m";

    private static final int LARGEUR = 46;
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
        if(motif == null) {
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
}
