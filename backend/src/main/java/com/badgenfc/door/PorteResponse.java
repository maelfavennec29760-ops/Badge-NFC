package com.badgenfc.door;

public record PorteResponse(
        Long id,
        Integer numero,
        String nom,
        String svgId,
        Long zoneId,
        String zoneNom
) {
    // Convertit une entité Porte en DTO de réponse
    public static PorteResponse depuis(Porte porte) {
        return new PorteResponse(
                porte.getId(),
                porte.getNumero(),
                porte.getNom(),
                porte.getSvgId(),
                porte.getZone().getId(),
                porte.getZone().getNom()
        );
    }
}
