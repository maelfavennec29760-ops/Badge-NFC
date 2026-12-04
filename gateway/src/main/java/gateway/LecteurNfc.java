package gateway;


import org.springframework.stereotype.Component;

import javax.smartcardio.*;
import java.util.HexFormat;
import java.util.List;

@Component
public class LecteurNfc {
    // Commande APDU standard "donne-moi l'UID de la carte"
    private static final CommandAPDU LIRE_UID =
            new CommandAPDU(new byte[]{(byte) 0xFF, (byte) 0xCA, 0x00, 0x00, 0x00});

    private CardTerminal lecteur;

    // Cherche le premier lecteur branché. Renvoie false s'il n'y en a aucun
    public boolean connecter() {
        try {
            List<CardTerminal> lecteurs = TerminalFactory.getDefault().terminals().list();
            if (lecteurs.isEmpty()) {
                return false;
            }
            lecteur = lecteurs.getFirst();
            return true;
        } catch (CardException e) {
            // Sous Windows, "aucun lecteur" lève une exception au lieu d'une liste vide
            return false;
        }
    }

    public String nomLecteur() {
        return lecteur.getName();
    }

    // Attend une carte pendant au plus "delaiMs" millisecondes
    public boolean attendreCarte(long delaiMs) throws CardException {
        return lecteur.waitForCardPresent(delaiMs);
    }

    // Attend que la carte soit retirée (0 = sans limite de temps)
    public void attendreRetrait(long delaiMs) throws CardException {
        lecteur.waitForCardAbsent(delaiMs);
    }

    // Lit l'UID de la carte posée, en hexadécimal (ex : "04A2B3C4")
    public String lireUid() throws CardException {
        Card carte = lecteur.connect("*");
        try {
            ResponseAPDU reponse = carte.getBasicChannel().transmit(LIRE_UID);
            if (reponse.getSW() != 0x9000) {
                throw new CardException("Réponse inattendue du lecteur : " + Integer.toHexString(reponse.getSW()));
            }
            return HexFormat.of().withUpperCase().formatHex(reponse.getData());
        } finally {
            carte.disconnect(false);
        }
    }


}
