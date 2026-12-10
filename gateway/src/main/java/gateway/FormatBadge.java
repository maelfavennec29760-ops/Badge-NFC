package gateway;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public final class FormatBadge {
    // Bloc de données utilisés. Le 7 est le trailer du secteur 1 (les clés) : on le saute
    public static final int[] BLOCS = {4, 5, 6, 8};
    public static final int TAILLE_MAX = BLOCS.length * 16; // 64 octets

    private FormatBadge() {

    }

    // Texte -> 64 octets, complétés par des 0
    public static byte[] encoder(String contenu) {
        byte[] octets = contenu.getBytes(StandardCharsets.US_ASCII);
        if (octets.length > TAILLE_MAX) {
            throw new IllegalArgumentException("Contenu trop long : " + octets.length + " octets");
        }
        return Arrays.copyOf(octets, TAILLE_MAX);
    }

    // 64 octets -> texte, en s'arrêtant au premier 0
    public static String decoder(byte[] donnees) {
        int fin = 0;
        while (fin < donnees.length && donnees[fin] != 0) {
            fin++;
        }
        return new String(donnees, 0, fin, StandardCharsets.US_ASCII);
    }
}
