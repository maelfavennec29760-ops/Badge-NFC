package gateway;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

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

    // Retrouve les droits d'un badge dans la copie locale
    @Transactional
    public Optional<DroitBadge> trouver(UUID badgeUuid) {
        List<Integer> portes = jdbc.queryForList(
                "SELECT numero_porte FROM droit_porte WHERE badge_uuid = ?",
                Integer.class, badgeUuid.toString());
        return jdbc.query("SELECT * FROM droit_badge WHERE badge_uuid = ?",
                (ligne, numero) -> new DroitBadge(
                        badgeUuid,
                        ligne.getString("uid_carte"),
                        ligne.getBoolean("bloque"),
                        ligne.getString("salarie"),
                        ligne.getBoolean("actif"),
                        ligne.getBoolean("acces_dimanche"),
                        portes),
                badgeUuid.toString()).stream().findFirst();
    }

    // Bloque l'ancien badge et donne ses droits au nouveau. Tout réussi, ou rien ne change
    @Transactional
    public void remplacerBadge(DroitBadge ancien, UUID nouveauUuid, String uidCarte) {
        jdbc.update("UPDATE droit_badge SET bloque = 1 WHERE badge_uuid = ?", ancien.badgeUuid().toString());
        jdbc.update("INSERT INTO droit_badge (badge_uuid, uid_carte, bloque, salarie, actif, acces_dimanche) VALUES (?, ?, ?, ?, ?, ?)",
                nouveauUuid.toString(), uidCarte, false, ancien.salarie(), ancien.actif(), ancien.accesDimanche());
        for (Integer numeroPorte : ancien.portes()) {
            jdbc.update("INSERT INTO droit_porte (badge_uuid, numero_porte) VALUES (?, ?)", nouveauUuid.toString(), numeroPorte);
        }
        jdbc.update("INSERT INTO encodage_en_attente (badge_uuid, ancien_badge_uuid, uid_carte) VALUES (?, ?, ?)",
                nouveauUuid.toString(), ancien.badgeUuid().toString(), uidCarte);
    }

    // Les badges qu'on peut remplacer hors ligne : salarié actif, badge non bloqué
    public List<DroitBadge> listerRemplacable() {
        List<String> identifiants = jdbc.queryForList(
                "SELECT badge_uuid FROM droit_badge WHERE bloque = 0 AND actif = 1 ORDER BY salarie", String.class);
        return identifiants.stream()
                .map(identifiant -> trouver(UUID.fromString(identifiant)))
                .flatMap(Optional::stream)
                .toList();
    }
}
