package gateway;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

@Component
public class MenuDemarrage {
    private final Scanner scanner = new Scanner(System.in);

    public ModeFonctionnement choisir() {
        System.out.println();
        System.out.println("Mode de fonctionnement");
        System.out.println(" 1. Porte");
        System.out.println(" 2. Pointeuse");
        int choix = lireEntier("Ton choix : ", 1, 2);
        if (choix == 2) {
            return ModeFonctionnement.pointeuse();
        }
        int numero = lireEntier("Numéro de la porte : ", 1, 999);
        return ModeFonctionnement.porte(numero);
    }

    // Vrai si quelqu'un a appuyé sur Entrée. Ne bloque pas : la porte continue de lire les cartes
    public boolean entreeAppuyee() {
        try {
            if (System.in.available() == 0) return false;
            scanner.nextLine(); // On vide ce qui a été taper
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public String demanderPin() {
        System.out.print("PIN d'encodage : ");
        return scanner.nextLine().trim();
    }

    // Affiche les salariés et renvoie le badge à remplacer, ou null si on annule
    public DroitBadge choisirSalarie(List<DroitBadge> badges) {
        System.out.println("Quel badge remplacer ?");
        System.out.println("0. Annuler");
        for (int i = 0; i < badges.size(); i++) {
            System.out.println(" " + (i + 1) + ". " + badges.get(i).salarie());
        }
        int choix = lireEntier("Ton choix : ", 0, badges.size());
        if (choix == 0) return null;
        return badges.get(choix - 1);
    }

    // Repose la question tant que la réponse n'est pas un nombre entre min et max
    private int lireEntier(String question, int min, int max) {
        while (true) {
            System.out.print(question);
            String saisie = scanner.nextLine().trim();
            try {
                int valeur = Integer.parseInt(saisie);
                if (valeur >= min && valeur <= max) {
                    return valeur;
                }
            } catch (NumberFormatException e) {
                // Pas un nombre : on redemande
            }
            System.out.println("Réponse invalide : entrer un nombre entre " + min + " et " + max);
        }
    }
}
