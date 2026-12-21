package gateway;

import java.time.Instant;
import java.util.List;

public record ExportDroitsResponse(Instant genereLe, List<DroitBadge> badges) {
}
