import { appelApi } from './client'
import type { Utilisateur, UtilisateurRequete } from './types'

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

export function creerUtilisateur(requete: UtilisateurRequete): Promise<Utilisateur> {
    return appelApi<Utilisateur>("/api/utilisateurs", {
        method: "POST",
        body: JSON.stringify(requete)
    })
}

export function modifierUtilisateur(utilisateurId: number, requete: UtilisateurRequete): Promise<Utilisateur> {
    return appelApi<Utilisateur>(`/api/utilisateurs/${utilisateurId}`, {
        method: "PUT",
        body: JSON.stringify(requete)
    })
}