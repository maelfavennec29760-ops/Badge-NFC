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

// Calqué sur PorteResponse.java
export type Porte = {
    id: number
    numero: number
    nom: string
    svgId: string | null
    zoneId: number
    zoneNom: string
}

// Calqué sur UtilisateurRequest.java
export type UtilisateurRequete = {
    matricule: string
    nom: string
    prenom: string
    service: string | null
    roleId: number
}

// Calqué sur RoleResponse.java
export type Role = {
    id: number
    nom: string
    accesDimanche: boolean
    groupeId: number
    groupeNom: string
    zoneIds: number[]
}

// Calqué sur GroupeResponse.java
export type Groupe = {
    id: number
    nom: string
}

// Calqué sur RoleRequest.java
export type RoleRequete = {
    nom: string
    accesDimanche: boolean
    groupeId: number
    zoneIds: number[]
}

// Calqué sur ZoneResponse.java
export type Zone = {
    id: number
    nom: string
}

// Calqué sur PorteRequest.java
export type PorteRequete = {
    numero: number
    nom: string
    svgId: string
    zoneId: number
}