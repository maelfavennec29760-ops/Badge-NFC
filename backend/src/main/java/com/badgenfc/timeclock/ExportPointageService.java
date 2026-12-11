package com.badgenfc.timeclock;

import com.badgenfc.error.RessourceIntrouvableException;
import com.badgenfc.user.Utilisateur;
import com.badgenfc.user.UtilisateurRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.*;
import java.time.format.DateTimeFormatter;

@Service
public class ExportPointageService {
    private static final String SEPARATEUR = ";";
    // Marqueur invisible en tête de fichier : il dit à Excel "ce fichier est en UTF-8" (sinon "SalariÃ©")
    private static final String BOM = "\uFEFF";
    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH:mm");
    private static final String[] TITRES = {"Date", "Salarié", "Entrée", "Sortie", "Durée", "Statut", "Retard", "Oubli"};

    private final BilanPointageService bilanPointageService;
    private final UtilisateurRepository utilisateurRepository;
    private final ZoneId zone;

    public ExportPointageService(BilanPointageService bilanPointageService, UtilisateurRepository utilisateurRepository, Clock horloge) {
        this.bilanPointageService = bilanPointageService;
        this.utilisateurRepository = utilisateurRepository;
        this.zone = horloge.getZone();
    }

    @Transactional(readOnly = true)
    public String exporterSemaineCsv(Long utilisateurId, LocalDate date) {
        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new RessourceIntrouvableException("Utilisateur introuvable : " + utilisateurId));
        String salarie = utilisateur.getPrenom() + " " + utilisateur.getNom();
        BilanSemaine bilan = bilanPointageService.bilanSemaine(utilisateurId, date);
        StringBuilder csv = new StringBuilder(BOM);
        ligne(csv, TITRES);
        for (BilanJour jour : bilan.jours()) {
            boolean premiereSession = true;
            for (SessionTravail session : jour.sessions()) {
                ligne(csv, valeurSessions(jour, session, salarie, premiereSession));
                premiereSession = false;
            }
        }
        csv.append("\r\n");
        ligne(csv, "", "", "", "Total semaine", duree(bilan.heures()), "", "", "");
        ligne(csv, "", "", "", "Heures supp", duree(bilan.heuresSupplementaires()), "", "", "");
        return csv.toString();
    }

    @Transactional(readOnly = true)
    public byte[] exporterSemaineExcel(Long utilisateurId, LocalDate date) {
        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new RessourceIntrouvableException("Utilisateur introuvable :" + utilisateurId));
        String salarie = utilisateur.getPrenom() + " " + utilisateur.getNom();
        BilanSemaine bilan = bilanPointageService.bilanSemaine(utilisateurId, date);
        try (XSSFWorkbook classeur = new XSSFWorkbook();
             ByteArrayOutputStream sortie = new ByteArrayOutputStream()) {
            Sheet feuille = classeur.createSheet("Semaine du " + bilan.lundi());
            // Styles
            Font gras = classeur.createFont();
            gras.setBold(true);
            CellStyle styleTitre = classeur.createCellStyle();
            styleTitre.setFont(gras);
            styleTitre.setFillBackgroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            styleTitre.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            CellStyle styleOubli = classeur.createCellStyle();
            styleOubli.setFillForegroundColor(IndexedColors.ROSE.getIndex());
            styleOubli.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            CellStyle styleTotal = classeur.createCellStyle();
            styleTotal.setFont(gras);
            // Ligne des titres
            ecrireLigne(feuille, 0, TITRES, styleTitre);
            // Une ligne par session
            int numeroLigne = 1;
            for (BilanJour jour : bilan.jours()) {
                boolean premiereSession = true;
                for (SessionTravail session : jour.sessions()) {
                    String[] valeurs = valeurSessions(jour, session, salarie, premiereSession);
                    CellStyle style = session.statut() == StatutSession.OUBLI ? styleOubli : null;
                    ecrireLigne(feuille, numeroLigne++, valeurs, style);
                    premiereSession = false;
                }
            }
            // Les totaux, après une ligne vide
            numeroLigne++;
            ecrireLigne(feuille, numeroLigne++, new String[]{"", "", "", "Total semaine", duree(bilan.heures())}, styleTotal);
            ecrireLigne(feuille, numeroLigne++, new String[]{"", "", "", "Heures supp", duree(bilan.heuresSupplementaires())}, styleTotal);
            // La finition
            feuille.createFreezePane(0, 1);
            for (int colonne = 0; colonne < TITRES.length; colonne++) {
                feuille.autoSizeColumn(colonne);
            }
            classeur.write(sortie);
            return sortie.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible de générer le fichier Excel", e);
        }
    }

    // Méthode internes

    private void ligne(StringBuilder csv, String... valeurs) {
        for (int i = 0; i < valeurs.length; i++) {
            if (i > 0) {
                csv.append(SEPARATEUR);
            }
            csv.append(echapper(valeurs[i]));
        }
        csv.append("\r\n");
    }

    // Protège une valeur : guillemets si elle contient le séparateur, et neutralise les formules Excel
    private String echapper(String valeur) {
        if (valeur == null || valeur.isEmpty()) {
            return "";
        }
        // Injection de formule : un nom commençant par "=" serait exécuté par Excel
        if ("=+-@".indexOf(valeur.charAt(0)) >= 0) {
            valeur = "'" + valeur;
        }
        if (valeur.contains(SEPARATEUR) || valeur.contains("\"") || valeur.contains("\n")) {
            valeur = "\"" + valeur.replace("\"", "\"\"") + "\"";
        }
        return valeur;
    }

    private String heure(Instant instant) {
        return instant == null ? "" : instant.atZone(zone).format(HEURE);
    }

    private String duree(Duration duree) {
        return String.format("%dh%02d", duree.toHours(), duree.toMinutesPart());
    }

    // Les 8 valeurs d'une ligne, communes au CSV et à l'Excel
    private String[] valeurSessions(BilanJour jour, SessionTravail session, String salarie, boolean premiereSession) {
        return new String[]{
                jour.jour().toString(),
                salarie,
                heure(session.entree()),
                heure(session.sortie()),
                session.sortie() == null ? "" : duree(session.duree()),
                session.statut().name(),
                premiereSession && !jour.retard().isZero() ? duree(jour.retard()) : "",
                session.statut() == StatutSession.OUBLI ? "OUI" : "NON"
        };
    }

    // Ecrit une ligne de cellules texte, avec un style (ou aucun si null)
    private void ecrireLigne(Sheet feuille, int numero, String[] valeurs, CellStyle style) {
        Row ligne = feuille.createRow(numero);
        for (int i = 0; i < valeurs.length; i++) {
            Cell cellule = ligne.createCell(i);
            cellule.setCellValue(valeurs[i]);
            if (style != null) {
                cellule.setCellStyle(style);
            }
        }
    }
}
