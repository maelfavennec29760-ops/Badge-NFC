package com.badgenfc.gateway;

import java.util.List;
import java.util.UUID;

public record DroitBadge(UUID badgeUuid, String uidCarte, boolean bloque, String salarie, boolean actif, boolean accesDimanche, List<Integer> portes) {
}
