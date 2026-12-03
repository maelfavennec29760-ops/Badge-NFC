import javax.smartcardio.*;
import java.util.HexFormat;
import java.util.List;

public class LireCarte {
    // APDU de l'ACR122U pour lire l'UID de la carte posée
    private static final byte[] LIRE_UID = {
        (byte) 0xFF, (byte) 0xCA, 0x00, 0x00, 0x00
    };
    private static final byte[] LIRE_PAGE_3 = {
        (byte) 0xFF, (byte) 0xB0, 0x00, 0x03, 0x10
    };

    public static void main(String[] args) throws CardException {
        
        // Lister les lecteurs branchés
        List<CardTerminal> lecteurs = TerminalFactory.getDefault().terminals().list();
        if(lecteurs.isEmpty()) {
            System.out.println("Aucun lecteur trouvé.");
            return;
        }
        CardTerminal lecteur = lecteurs.get(0);
        System.out.println("Lecteur : " + lecteur.getName());

        HexFormat hex = HexFormat.ofDelimiter(":").withUpperCase();

        // Boucle : une carte après l'autre
        while (true) {
            System.out.println("Posez une carte...");
            lecteur.waitForCardPresent(0);
            Card carte = lecteur.connect("*");
            CardChannel canal = carte.getBasicChannel();

            // Envoyer l'APDU et lire la réponse
            ResponseAPDU response = canal.transmit(new CommandAPDU(LIRE_UID));
            ResponseAPDU memoire = canal.transmit(new CommandAPDU(LIRE_PAGE_3));
            if(response.getSW() == 0x9000) {
                System.out.println("UID : " + hex.formatHex(response.getData()));
            } else {
                System.out.printf("Erreur du lecteur : %04X%n", response.getSW());
            }
            if(memoire.getSW() == 0x9000) {
                byte taille = memoire.getData()[2];
                String modele = switch (taille) {
                    case 0x12 -> "NTAG213";
                    case 0x3E -> "NTAG215";
                    case 0x6D -> "NTAG216";
                    default -> String.format("NTAG inconnue (taille %02X)", taille);
                };
                System.out.println("Modèle : " + modele);
            } else {
                System.out.printf("Mémoire illisible (statut %04X) : ce n'est pas une NTAG%n", memoire.getSW());
            }
            carte.disconnect(false);
            lecteur.waitForCardAbsent(0);
        }
    }
}