package gateway;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.smartcardio.*;
import java.lang.reflect.Field;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

@Component
public class LecteurNfc {
    // Commande APDU standard "donne-moi l'UID de la carte"
    private static final CommandAPDU LIRE_UID =
            new CommandAPDU(new byte[]{(byte) 0xFF, (byte) 0xCA, 0x00, 0x00, 0x00});
    private static final byte[] CLE_PAR_DEFAUT = {
            (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF,
    };
    private static final Logger log = LoggerFactory.getLogger(LecteurNfc.class);
    private CardTerminal lecteur;

    // Cherche le premier lecteur branché. Renvoie false s'il n'y en a aucun
    public boolean connecter() {
        // On repart toujours d'une connexion neuve : l'ancienne est peut-être morte (bug Windows)
        reinitialiserContextePcsc();
        try {
            // GetInstance crée une nouvelle fabrique à chaque fois (getDefault la garderait en cache)
            List<CardTerminal> lecteurs = TerminalFactory.getInstance("PC/SC", null).terminals().list();
            if (lecteurs.isEmpty()) {
                return false;
            }
            lecteur = lecteurs.getFirst();
            return true;
        } catch (CardException | NoSuchAlgorithmException e) {
            return false;
        }
    }

    // Contourne un bug connu de Java sous Windows : quand le dernier lecteur est débranché, Windows arrête son service
    // "carte à puce" et le contexte gardé par Java devient invalide pour toujours.
    // On oublie donc la connexion ET les lecteur déjà connus (qui retiennent l'ancienne connexion) pour que Java
    // recrée tout au prochain essai
    private void reinitialiserContextePcsc() {
        try {
            Class<?> classe = Class.forName("sun.security.smartcardio.PCSCTerminals");
            Field contexte = classe.getDeclaredField("contextId");
            contexte.setAccessible(true);
            contexte.setLong(null, 0L);
            Field lecteursConnus = classe.getDeclaredField("terminals");
            lecteursConnus.setAccessible(true);
            ((Map<?, ?>) lecteursConnus.get(null)).clear();
        } catch (ReflectiveOperationException | RuntimeException e) {
            log.warn("Impossible de réinitialisé la contexte PC/SC : {}", e.getMessage());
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

    // Indique le type de la carte posée, d'après son ATR
    public String typeCarte() throws CardException {
        Card carte = lecteur.connect("*");
        try {
            byte[] atr = carte.getATR().getBytes();
            if (atr.length < 15) {
                return "Inconnu";
            }
            int code = ((atr[13] & 0xFF) << 8) | (atr[14] & 0xFF);
            return switch (code) {
                case 0x0001 -> "MIFARE Classic 1K";
                case 0x0002 -> "MIFARE Classic 4K";
                case 0x0003 -> "MIFARE Ultralight (ou NTAG)";
                default -> "Inconnu (code " + Integer.toHexString(code) + ")";
            };
        } finally {
            carte.disconnect(false);
        }
    }

    // Lit les 16 octets d'un bloc d'une carte MIFARE Classic
    public byte[] lireBloc(int bloc) throws CardException {
        Card carte = lecteur.connect("*");
        try {
            CardChannel canal = carte.getBasicChannel();
            authentifier(canal, bloc, CLE_PAR_DEFAUT);
            ResponseAPDU reponse = canal.transmit(new CommandAPDU(0xFF, 0xB0, 0x00, bloc, 16));
            verifier(reponse, "Lecture du bloc " + bloc);
            return reponse.getData();
        } finally {
            carte.disconnect(false);
        }
    }

    // Écrit 16 octets dans un bloc de données d'une carte MIFARE Classic
    public void ecrireBloc(int bloc, byte[] donnees) throws CardException {
        // Sécurité : jamais d'écriture dans le bloc 0 (fabricant) ni dans un trailer (clé)
        if(bloc == 0 || bloc % 4 == 3) {
            throw new IllegalArgumentException("Écriture interdite dans le bloc " + bloc);
        }
        if(donnees.length != 16) {
            throw new IllegalArgumentException("Un bloc fait 16 octets, pas " + donnees.length);
        }
        Card carte = lecteur.connect("*");
        try {
            CardChannel canal = carte.getBasicChannel();
            authentifier(canal, bloc, CLE_PAR_DEFAUT);
            ResponseAPDU reponse = canal.transmit(new CommandAPDU(0xFF, 0xD6, 0x00, bloc, donnees));
            verifier(reponse, "Écriture du bloc " + bloc);
        } finally {
            carte.disconnect(false);
        }
    }

    //****** Méthode interne ******//

    // Charge la clé dans le lecteur, puis s'authentifie sur le secteur du bloc avec la clé A
    private void authentifier(CardChannel canal, int bloc, byte[] cle) throws CardException {
        // 1 - Charger la clé dans la mémoire du lecteur, à l'emplacement 0
        ResponseAPDU chargement = canal.transmit(new CommandAPDU(0xFF, 0x82, 0x00, 0x00, cle));
        verifier(chargement, "Chargement de la clé");
        // 2 - S'authentifié : version 01, 00, n° du bloc, type de clé (0x60 = clé A) emplacement 0
        byte[] donnees = {0x01, 0x00, (byte) bloc, 0x60, 0x00};
        ResponseAPDU authentification = canal.transmit(new CommandAPDU(0xFF, 0x86, 0x00, 0x00, donnees));
        verifier(authentification, "Authentification sur le bloc " + bloc);
    }

    // Lève une exception si la réponse n'est pas un succès (9000)
    private void verifier(ResponseAPDU reponse, String etape) throws CardException {
        if (reponse.getSW() != 0x9000) {
            throw new CardException(etape + " : échec (code "
                    + Integer.toHexString(reponse.getSW()) + ")"
            );
        }
    }
}
