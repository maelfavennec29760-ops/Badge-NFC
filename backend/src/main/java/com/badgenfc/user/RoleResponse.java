package com.badgenfc.user;

public record RoleResponse(
        Long id,
        String nom,
        boolean accesDimanche,
        Long groupeId,
        String groupeNom
){
    public static RoleResponse depuis(Role role) {
        return new RoleResponse(
                role.getId(),
                role.getNom(),
                role.isAccesDimanche(),
                role.getGroupe().getId(),
                role.getGroupe().getNom()
        );
    }
}
