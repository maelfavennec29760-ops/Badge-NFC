package gateway;


import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.smartcardio.*;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.lang.reflect.Field;
import java.security.NoSuchAlgorithmException;
import org.slf4j.Logger;

@Component
public class LecteurNfc {
    // Commande APDU standard "donne-moi l'UID de la carte"
    private static final CommandAPDU LIRE_UID =
            new CommandAPDU(new byte[]{(byte) 0xFF, (byte) 0xCA, 0x00, 0x00, 0x00});
    private static final Logger log = LoggerFactory.getLogger(LecteurNfc.class);
    private CardTerminal lecteur;

    // Cherche le premier lecteur branché. Renvoie false s'il n'y en a aucun
    public boolean connecter() {
        // On repart toujours d'une connexion neuve : l'ancienne est peut-être morte (bug Windows)
        reinitialiserContextePcsc();
        try {
            // GetInstance crée une nouvelle fabrique à chaque fois (getDefault la garderait en cache)
            List<CardTerminal> lecteurs = TerminalFactory.getInstance("PC/SC", null).terminals().list();
            if(lecteurs.isEmpty()) {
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


}
