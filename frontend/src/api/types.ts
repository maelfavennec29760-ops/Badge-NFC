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

export type ResultatAcces = "AUTORISE" | "REFUSE"

// Calqué sur MotifRefus.java
export type MotifRefus = 
    | "BADGE_INCONNU"
    | "BADGE_BLOQUE"
    | "SIGNATURE_INVALIDE"
    | "UTILISATEUR_INACTIF"
    | "ACCES_NON_AUTORISE"
    | "FERMETURE_DIMANCHE"
    | "CARTE_NON_CORRESPONDANTE"

// Une page de résultats, telle que Spring la renvoie (PagedModel)
export type PageResultat<T> = {
    content: T[]
    page :{
        size: number
        number: number // Commence à 0
        totalElements: number
        totalPages: number
    }
}

// Calqué sur JournalAccesDto.java
export type Passage = {
    id: number
    horodatage: string // Date au format ISO, en UTC
    resultat: ResultatAcces
    motif: MotifRefus | null // null si l'accès est autorisé
    uidCarte: string
    horsLigne: boolean
    porteId: number
    porteNom: string
    utilisateurId: number | null // null si le badge est inconnu
    utilisateurNom: string | null
}

export type StatutSession = "TERMINEE" | "EN_COURS" | "OUBLI"

// Calqué sur SessionTravail.java les durées sont au format ISO : "PT7H30M"
export type SessionTravail = {
    jour: string
    entree: string
    sortie: string | null // null si la session est en cours ou en oubli
    duree: string
    statut: StatutSession
}

// Calqué sur BilanJour.java
export type BilanJour = {
    jour: string
    sessions: SessionTravail[]
    heures: string
    ecart: string // Heures - 7h : peut être négatif, ex : "PT-1H-30M"
    retard: string // "PT0S" s'il n'y a pas de retard
    oubli: boolean // true si au moins une session du jour est en oubli
}

// Calqué sur BilanSemaine.java
export type BilanSemaine = {
    lundi: string
    jours: BilanJour[] // Seulement les jours avec des pointages
    heures: string
    heuresSupplementaires: string // Au-delà de 35h sinon "PT0S"
}

// Calqué sur PresentResponse.java
export type Present = {
    utilisateurId: number
    salarie: string
    depuis: string
}

// Calqué sur PassageEvenement.java (reçu par le flux SSE)
export type EvenementPassage = {
    evenementUuid: string
    horodatage: string
    salarie: string
    porte: string
    svgId: string
    resultat: ResultatAcces
    motif: MotifRefus | null
}

// Calqué sur PasserelleResponse.java
export type Passerelle = {
    id: number
    nom: string
}

// Calqué sur EncodageResponse.java
export type EncodageResponse = {
    badgeUuid: string
}

// Calqué sur EncodageEvenement.java
export type EvenementEncodage = {
    badgeUuid: string
    reussi: boolean
    salarie: string
    raison: string | null
}