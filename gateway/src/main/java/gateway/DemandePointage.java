package gateway;

import java.time.Instant;
import java.util.UUID;

public record DemandePointage(UUID evenementUuid, Instant horodatage, String uidCarte, String contenuBadge) {
}
