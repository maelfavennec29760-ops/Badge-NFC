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
    portesEnExceptionIds: number[]
    photoUrl: string | null
    creeLe: string
    statutBadge: StatutBadge | null
}

export type MotifBlocage = "PERDU" | "VOLE" | "DEPART" | "AUTRE"

// Calqué sur BadgeResponse.java
export type Badge = {
    id: number
    badgeUuid: string
    uidCarte: string
    statut: StatutBadge
    motifBlocage: MotifBlocage | null
    encodeLe: string
    bloqueLe: string | null
    utilisateurId: number
}

// Calculé sur PorteResponse.java
export type Porte = {
    id: number
    numero: number
    nom: string
    svgId: string | null
    zoneId: number
    zoneNom: string
}