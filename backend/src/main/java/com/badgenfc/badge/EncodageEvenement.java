package com.badgenfc.badge;

import java.util.UUID;

// Envoyé aux navigateurs quand une passerelle a fini un encodage
public record EncodageEvenement(UUID badgeUuid, boolean reussi, String salarie, String raison) {
}
