package gateway;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public class DroitsLocaux {
    private final JdbcTemplate jdbc;

    public DroitsLocaux(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Remplace toute la copie locale. En cas d'erreur, l'ancienne copie est conservé
    @Transactional
    public void remplacer(List<DroitBadge> badges) {
        jdbc.update("DELETE FROM droit_badge");
        jdbc.update("DELETE FROM droit_porte");
        for (DroitBadge badge : badges) {
            jdbc.update("INSERT INTO droit_badge (badge_uuid, uid_carte, bloque, salarie, actif, acces_dimanche) VALUES (?, ?, ?, ?, ?, ?)",
                    badge.badgeUuid().toString(), badge.uidCarte(), badge.bloque(),
                    badge.salarie(), badge.actif(), badge.accesDimanche());
            for (Integer numeroPorte : badge.portes()) {
                jdbc.update("INSERT INTO droit_porte (badge_uuid, numero_porte) VALUES (?, ?)",
                        badge.badgeUuid().toString(), numeroPorte);
            }
        }
    }
}
