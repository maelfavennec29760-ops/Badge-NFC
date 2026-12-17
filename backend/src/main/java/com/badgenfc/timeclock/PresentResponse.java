package com.badgenfc.timeclock;

import java.time.Instant;

public record PresentResponse(Long utilisateurId, String salarie, Instant depuis) {
}
