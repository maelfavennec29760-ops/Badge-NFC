package gateway;

import java.time.Instant;
import java.util.UUID;

public record DemandePassage(UUID evenementUuid, Instant horodatage, String uidCarte, String contenuBadge, Integer numeroPorte) {
}
