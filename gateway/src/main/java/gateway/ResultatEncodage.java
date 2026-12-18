package gateway;

import java.util.UUID;

public record ResultatEncodage(UUID badgeUuid, boolean reussi, String uidCarte, String raison) {
    public static ResultatEncodage reussite(UUID badgeUuid, String uidCarte) {
        return new ResultatEncodage(badgeUuid, true, uidCarte, null);
    }
    public static ResultatEncodage echec(UUID badgeUuid, String raison) {
        return new ResultatEncodage(badgeUuid, false, null, raison);
    }
}
