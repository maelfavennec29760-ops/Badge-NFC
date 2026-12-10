package com.badgenfc.timeclock;

import java.time.Instant;
import java.util.UUID;

public record PointageEvenement(
        UUID evenementUuid,
        Instant horodatage,
        String salarie,
        SensPointage sens,
        String pointeuse
) {
}
