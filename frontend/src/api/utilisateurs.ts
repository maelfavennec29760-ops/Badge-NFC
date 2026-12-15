import { appelApi } from './client'
import type { Utilisateur } from './types'

export function ajouterPorte(utilisateurId: number, porteId: number): Promise<Utilisateur> {
    return appelApi<Utilisateur>(`/api/utilisateurs/${utilisateurId}/portes/${porteId}`, {
        method: "POST"
    })
}

export function retirerPorte(utilisateurId: number, porteId: number): Promise<Utilisateur> {
    return appelApi<Utilisateur>(`/api/utilisateurs/${utilisateurId}/portes/${porteId}`, {
        method: "DELETE"
    })
}