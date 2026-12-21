package gateway;

import java.time.Instant;
import java.util.UUID;

public record PointageHorsLigne(UUID evenementUuid, Instant horodatage, UUID badgeUuid) {
}
