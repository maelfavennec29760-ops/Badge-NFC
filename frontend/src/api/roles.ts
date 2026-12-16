import { appelApi } from './client'
import type { Role, RoleRequete } from './types'

export function creerRole(requete: RoleRequete): Promise<Role> {
    return appelApi<Role>("/api/roles", {
        method: "POST",
        body: JSON.stringify(requete)
    })
}

export function modifierRole(roleId: number, requete: RoleRequete): Promise<Role> {
    return appelApi<Role>(`/api/roles/${roleId}`, {
        method: "PUT",
        body: JSON.stringify(requete)
    })
}

export function supprimerRole(roleId: number): Promise<void> {
    return appelApi<void>(`/api/roles/${roleId}`, {
        method: "DELETE"
    })
}