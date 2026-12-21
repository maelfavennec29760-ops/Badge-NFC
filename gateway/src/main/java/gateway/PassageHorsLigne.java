package gateway;

import java.time.Instant;
import java.util.UUID;

public record PassageHorsLigne(
        UUID evenementUuid, Instant horodatage, String uidCarte, String badgeUuid, Integer numeroPorte, String resultat, String motif
) {
}
