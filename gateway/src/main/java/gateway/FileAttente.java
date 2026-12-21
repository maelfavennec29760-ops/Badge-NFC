package gateway;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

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
}
