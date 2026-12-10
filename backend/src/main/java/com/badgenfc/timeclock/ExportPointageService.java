package com.badgenfc.timeclock;

import com.badgenfc.error.RessourceIntrouvableException;
import com.badgenfc.user.Utilisateur;
import com.badgenfc.user.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.format.DateTimeFormatter;

@Service
public class ExportPointageService {
    private static final String SEPARATEUR = ";";
    // Marqueur invisible en tête de fichier : il dit à Excel "ce fichier est en UTF-8" (sinon "SalariÃ©")
    private static final String BOM = "\uFEFF";
    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH:mm");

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
        ligne(csv, "Date", "Salarié", "Entrée", "Sortie", "Durée", "Statut", "Retard", "Oubli");
        for (BilanJour jour : bilan.jours()) {
            boolean premiereSession = true;
            for (SessionTravail session : jour.sessions()) {
                ligne(csv,
                        jour.jour().toString(),
                        salarie,
                        heure(session.entree()),
                        heure(session.sortie()),
                        session.sortie() == null ? "" : duree(session.duree()),
                        session.statut().name(),
                        premiereSession && !jour.retard().isZero() ? duree(jour.retard()) : "",
                        session.statut() == StatutSession.OUBLI ? "OUI" : "NON");
                premiereSession = false;
            }
        }
        csv.append("\r\n");
        ligne(csv, "", "", "", "Total semaine", duree(bilan.heures()), "", "", "");
        ligne(csv, "", "", "", "Heures supp", duree(bilan.heuresSupplementaires()), "", "", "");
        return csv.toString();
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
}
