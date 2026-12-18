package gateway;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.smartcardio.*;
import java.lang.reflect.Field;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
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
    // État LED (voir le tabeau des bits) : le vert clignote une fois, puis retour au rouge
    private static final int LED_VERT_PUIS_REPOS = 0xED;
    // Le rouge clignote, puis reste allumé
    private static final int LED_ROUGE_CLIGNOTE = 0x5D;
    // Commande "lecteur" : désactiver le bip automatique à la détection d'une carte
    private static final byte[] COUPER_BIP_AUTO = {(byte) 0xFF, 0x00, 0x52, 0x00, 0x00};
    // Code Windows pour envoyer une demande directement au lecteur : SCARD_CTL_CODE(3500)
    private static final int IOCTL_COMMANDE_LECTEUR = 0x310000 + 3500 * 4;
    // Vrais quand le bip automatique a été couper sur le lecteur actuel
    private boolean bipAutoCoupe;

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
            bipAutoCoupe = false;
            couperBipAutomatique();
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
        couperBipViaCarte(carte);
        try {
            ResponseAPDU reponse = transmettre(carte.getBasicChannel(), LIRE_UID);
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
            ResponseAPDU reponse = transmettre(canal, new CommandAPDU(0xFF, 0xB0, 0x00, bloc, 16));
            verifier(reponse, "Lecture du bloc " + bloc);
            return reponse.getData();
        } finally {
            carte.disconnect(false);
        }
    }

    // Écrit 16 octets dans un bloc de données d'une carte MIFARE Classic
    public void ecrireBloc(int bloc, byte[] donnees) throws CardException {
        // Sécurité : jamais d'écriture dans le bloc 0 (fabricant) ni dans un trailer (clé)
        if (bloc == 0 || bloc % 4 == 3) {
            throw new IllegalArgumentException("Écriture interdite dans le bloc " + bloc);
        }
        if (donnees.length != 16) {
            throw new IllegalArgumentException("Un bloc fait 16 octets, pas " + donnees.length);
        }
        Card carte = lecteur.connect("*");
        try {
            CardChannel canal = carte.getBasicChannel();
            authentifier(canal, bloc, CLE_PAR_DEFAUT);
            ResponseAPDU reponse = transmettre(canal, new CommandAPDU(0xFF, 0xD6, 0x00, bloc, donnees));
            verifier(reponse, "Écriture du bloc " + bloc);
        } finally {
            carte.disconnect(false);
        }
    }

    // Badge autorisé : LED verte et un bip
    public void signalerAutorise() throws CardException {
        // T1 = 0,5s (vert + bip), T2 = 0,1s, 1 répétition, bip pendant T1
        piloterLedBuzzer(LED_VERT_PUIS_REPOS, 0x05, 0x01, 0x01, 0x01);
    }

    // Badge refusé : LED rouge qui clignote et deux bips
    public void signalerRefuse() throws CardException {
        // T1 = 0,2s (rouge + bip), T2 = O,2s (pause), 2 bips pendant T1
        piloterLedBuzzer(LED_ROUGE_CLIGNOTE, 0x02, 0x02, 0x02, 0x01);
    }

    // Lit le contenu du badge ("uuid.signature") réparti sur les blocs de FormatBadge,
    // et prévient après chaque bloc lu (pour la barre de progression)
    public String lireContenuBadge(Runnable apresChaqueBloc) throws CardException {
        byte[] donnees = new byte[FormatBadge.TAILLE_MAX];
        for (int i = 0; i < FormatBadge.BLOCS.length; i++) {
            System.arraycopy(lireBloc(FormatBadge.BLOCS[i]), 0, donnees, i * 16, 16);
            apresChaqueBloc.run();
        }
        return FormatBadge.decoder(donnees);
    }

    // Version sans suivi, pour les passages et OutilEcritureBadge
    public String lireContenuBadge() throws CardException {
        return lireContenuBadge(() -> {});
    }

    // Ecrit le contenu du badge sur les blocs de FormatBadge,
    // et prévient après chaque bloc écrit (pour la barre de progression)
    public void ecrireContenuBadge(String contenu, Runnable apresChaqueBloc) throws CardException {
        byte[] donnees = FormatBadge.encoder(contenu);
        for (int i = 0; i < FormatBadge.BLOCS.length; i++) {
            ecrireBloc(FormatBadge.BLOCS[i], Arrays.copyOfRange(donnees, i * 16, i * 16 + 16));
            apresChaqueBloc.run();
        }
    }

    // Version sans suivi, pour OutilEcritureBadge
    public void ecrireContenuBadge(String contenu) throws CardException {
        ecrireContenuBadge(contenu, () -> {});
    }

    //****** Méthode interne ******//

    // Charge la clé dans le lecteur, puis s'authentifie sur le secteur du bloc avec la clé A
    private void authentifier(CardChannel canal, int bloc, byte[] cle) throws CardException {
        // 1 - Charger la clé dans la mémoire du lecteur, à l'emplacement 0
        ResponseAPDU chargement = transmettre(canal, new CommandAPDU(0xFF, 0x82, 0x00, 0x00, cle));
        verifier(chargement, "Chargement de la clé");
        // 2 - S'authentifié : version 01, 00, n° du bloc, type de clé (0x60 = clé A) emplacement 0
        byte[] donnees = {0x01, 0x00, (byte) bloc, 0x60, 0x00};
        ResponseAPDU authentification = transmettre(canal, new CommandAPDU(0xFF, 0x86, 0x00, 0x00, donnees));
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

    // PLAN A
    // Testé le 04/12/2026 avec le pilote générique de Microsoft : ECHEC ("Unknow error 0x01", le pilote bloque les commandes directes)
    // Devrais fonctionner avec le pilote officiel d'ACS (non vérifié). Conserver pour éviter le bip au tout premier badge sur un PC équipé
    // de ce pilote. En cas d'échec, le plan B prend le relais
    private void couperBipAutomatique() {
        try {
            Card connexionDirecte = lecteur.connect("DIRECT");
            try {
                connexionDirecte.transmitControlCommand(IOCTL_COMMANDE_LECTEUR, COUPER_BIP_AUTO);
                bipAutoCoupe = true;
            } finally {
                connexionDirecte.disconnect(false);
            }
        } catch (CardException e) {
            Throwable cause = (e.getCause() != null) ? e.getCause() : e;
            log.warn("Impossible de couper le bip automatique : {}", cause.getMessage());
        }
    }

    // PLAN B
    // Testé le 04/12/2026 avec le pilote Microsoft : FONCTIONNE. Ce chemin passe par l'envoi normal d'une commande (transmit), que tous les pilotes
    // acceptent. Limite : le tout premier badge déclenche encore le bip automatique, avant que la commande ait pu être envoyé
    private void couperBipViaCarte(Card carte) {
        if (bipAutoCoupe) {
            return;
        }
        try {
            ResponseAPDU reponse = transmettre(carte.getBasicChannel(), new CommandAPDU(COUPER_BIP_AUTO));
            if (reponse.getSW1() == 0x90) {
                bipAutoCoupe = true;
                log.info("Bip automatique coupé (via la carte)");
            }
        } catch (CardException e) {
            log.warn("Impossible de couper le bip automatique : {}", e.getMessage());
        }
    }

    // Envoie la commande LED / buzzer au lecteur (une carte doit être posée)
    private void piloterLedBuzzer(int etatLed, int t1, int t2, int repetitions, int buzzer) throws CardException {
        Card carte = lecteur.connect("*");
        try {
            byte[] donnees = {(byte) t1, (byte) t2, (byte) repetitions, (byte) buzzer};
            ResponseAPDU reponse = transmettre(carte.getBasicChannel(),
                    new CommandAPDU(0xFF, 0x00, 0x40, etatLed, donnees));
            // Particularité : le lecteur répond "90" suivis de l'état des LED, et non "9000"
            if (reponse.getSW1() != 0x90) {
                throw new CardException("Pilotage LED/Buzzer : échec (code " + Integer.toHexString(reponse.getSW()) + ")");
            }
        } finally {
            carte.disconnect(false);
        }
    }

    // Envoie une commande à la carte. Une carte d'un autre type (bancaire...) peut répondre de façon inattendue :
    // on en fait une CardException, comme une carte retirée trop vite
    private ResponseAPDU transmettre(CardChannel canal, CommandAPDU commande) throws CardException {
        try {
            return canal.transmit(commande);
        } catch (IllegalArgumentException e) {
            throw new CardException("Carte non prise en charge (" + e.getMessage() + ")", e);
        }
    }

}
