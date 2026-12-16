package com.badgenfc.user;

import com.badgenfc.door.Zone;

import java.util.List;

public record RoleResponse(
        Long id,
        String nom,
        boolean accesDimanche,
        Long groupeId,
        String groupeNom,
        List<Long> zoneIds
){
    public static RoleResponse depuis(Role role) {
        return new RoleResponse(
                role.getId(),
                role.getNom(),
                role.isAccesDimanche(),
                role.getGroupe().getId(),
                role.getGroupe().getNom(),
                role.getZones().stream()
                        .map(Zone::getId)
                        .sorted()
                        .toList()
        );
    }
}
