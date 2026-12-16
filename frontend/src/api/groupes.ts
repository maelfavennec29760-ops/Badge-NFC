import { appelApi } from './client'
import type { Groupe } from './types'

export function creerGroupe(nom: string): Promise<Groupe> {
    return appelApi<Groupe>("/api/groupes", {
        method: "POST",
        body: JSON.stringify({ nom })
    })
}

export function modifierGroupe(groupeId: number, nom: string): Promise<Groupe> {
    return appelApi<Groupe>(`/api/groupes/${groupeId}`, {
        method: "PUT",
        body: JSON.stringify({ nom })
    })
}

export function supprimerGroupe(groupeId: number): Promise<void> {
    return appelApi<void>(`/api/groupes/${groupeId}`, {
        method: "DELETE"
    })
}