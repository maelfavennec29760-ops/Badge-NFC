package gateway;

import org.springframework.stereotype.Component;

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

    // Repose la question tant que la réponse n'est pas un nombre entre min et max
    private int lireEntier(String question, int min, int max) {
        while (true) {
            System.out.print(question);
            String saisie = scanner.nextLine().trim();
            try {
                int valeur = Integer.parseInt(saisie);
                if(valeur >= min && valeur <= max) {
                    return valeur;
                }
            } catch (NumberFormatException e) {
                // Pas un nombre : on redemande
            }
            System.out.println("Réponse invalide : entrer un nombre entre " + min + " et " + max);
        }
    }
}
