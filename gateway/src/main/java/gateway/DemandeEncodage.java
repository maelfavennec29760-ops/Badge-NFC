package gateway;

import java.util.UUID;

public record DemandeEncodage(UUID badgeUuid, String contenu, String nomAffiche) {
}
