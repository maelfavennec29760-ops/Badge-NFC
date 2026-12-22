package gateway;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public class FileAttente {
    private final JdbcTemplate jdbc;

    public FileAttente(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Range un passage, en attendant le retour du serveur
    public void ajouter(PassageHorsLigne passage) {
        jdbc.update("INSERT INTO passage_en_attente (evenement_uuid, horodatage, uid_carte, badge_uuid, numero_porte, resultat, motif) VALUES (?, ?, ?, ?, ?, ?, ?)",
            passage.evenementUuid().toString(),
            passage.horodatage().toString(),
            passage.uidCarte(),
            passage.badgeUuid(),
            passage.numeroPorte(),
            passage.resultat(),
            passage.motif());
    }

    // Tous les passages en attente, du plus ancien au plus récent
    public List<PassageHorsLigne> lister() {
        return jdbc.query("SELECT * FROM passage_en_attente ORDER BY id ASC",
                (ligne, numero) -> new PassageHorsLigne(
                        UUID.fromString(ligne.getString("evenement_uuid")),
                        Instant.parse(ligne.getString("horodatage")),
                        ligne.getString("uid_carte"),
                        ligne.getString("badge_uuid"),
                        ligne.getInt("numero_porte"),
                        ligne.getString("resultat"),
                        ligne.getString("motif")));
    }

    // Retire un passage, une fois reçu par le serveur
    public void supprimer(UUID evenementUuid) {
        jdbc.update("DELETE FROM passage_en_attente WHERE evenement_uuid = ?", evenementUuid.toString());
    }

    // Range un pointage, en attendant le retour du serveur
    public void ajouterPointage(PointageHorsLigne pointage) {
        jdbc.update("INSERT INTO pointage_en_attente (evenement_uuid, horodatage, badge_uuid) VALUES (?, ?, ?)",
                pointage.evenementUuid().toString(),
                pointage.horodatage().toString(),
                pointage.badgeUuid().toString());
    }

    // Tous les pointages en attente, du plus ancien au plus récent
    public List<PointageHorsLigne> listerPointages() {
        return jdbc.query("SELECT * FROM pointage_en_attente ORDER BY id ASC",
                (ligne, numero) -> new PointageHorsLigne(
                        UUID.fromString(ligne.getString("evenement_uuid")),
                        Instant.parse(ligne.getString("horodatage")),
                        UUID.fromString(ligne.getString("badge_uuid"))));
    }

    // Retire un pointage, une fois reçu par le serveur
    public void supprimerPointage(UUID evenementUuid) {
        jdbc.update("DELETE FROM pointage_en_attente WHERE evenement_uuid = ?", evenementUuid.toString());
    }

    // Tous les encodages en attente, du plus ancien au plus récent
    public List<EncodageHorsLigne> listerEncodages() {
        return jdbc.query("SELECT * FROM encodage_en_attente ORDER BY id ASC",
                (ligne, numero) -> new EncodageHorsLigne(
                        UUID.fromString(ligne.getString("badge_uuid")),
                        UUID.fromString(ligne.getString("ancien_badge_uuid")),
                        ligne.getString("uid_carte")));
    }

    // Retire un encodage, une fois reçu par le serveur
    public void supprimerEncodage(UUID badgeUuid) {
        jdbc.update("DELETE FROM encodage_en_attente WHERE badge_uuid = ?", badgeUuid.toString());
    }
}
