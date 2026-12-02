package com.badgenfc.door;

public record ZoneResponse(Long id, String nom) {
    // Convertit une entité Zone en DTO de réponse
    public static ZoneResponse depuis(Zone zone) { return new ZoneResponse(zone.getId(), zone.getNom()); }
}
