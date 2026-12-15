export type StatutBadge = "ACTIF" | "BLOQUE"

// Calqué sur UtilisateurResponse.java
export type Utilisateur = {
    id: number
    matricule: string
    nom: string
    prenom: string
    service: string | null
    actif: boolean
    roleId: number
    roleNom: string
    porteEnExceptionIds: number[]
    photoUrl: string | null
    creeLe: string
    statutBadge: StatutBadge | null
}