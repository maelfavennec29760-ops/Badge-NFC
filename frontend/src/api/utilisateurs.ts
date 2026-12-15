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

export function envoyerPhoto(utilisateurId: number, fichier: File): Promise<Utilisateur> {
    // Un fichier ne s'envoie pas en JSON -> on utilise un FormData
    const formulaire = new FormData()
    formulaire.append("fichier", fichier)
    return appelApi<Utilisateur>(`/api/utilisateurs/${utilisateurId}/photo`, {
        method: "POST",
        body: formulaire
    })
}