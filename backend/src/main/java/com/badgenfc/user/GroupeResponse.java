package com.badgenfc.user;

public record GroupeResponse(Long id, String nom) {
    // Convertit une entité Groupe en DTO de réponse
    public static GroupeResponse depuis(Groupe groupe) {
        return new GroupeResponse(groupe.getId(), groupe.getNom());
    }
}
