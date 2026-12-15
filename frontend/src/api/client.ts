import { effacerToken, lireToken } from "../auth/token"

// Erreur dédiée : le hook saura la reconnaître pour renvoyer vers la connexion
export class SessionExpireeError extends Error {
    constructor() {
        super("La session a expiré, reconnectez-vous")
        this.name = "SessionExpireeError"
    }
}

export async function lireErreur(reponse: Response): Promise<string> {
    const secours = `Erreur du serveur (${reponse.status})`
    try {
        const probleme: { detail?: string; erreurs?: Record<string, string> } = await reponse.json()
        if(probleme.erreurs) return Object.values(probleme.erreurs).join(". ")
        return probleme.detail ?? secours
    } catch {
        return secours // Réponse vide, ou pas en JSON
    }
}

async function envoyer(chemin: string, options: RequestInit = {}): Promise<Response> {
    const enTetes = new Headers(options.headers)
    const token = lireToken()
    if(token) {
        enTetes.set("Authorization", `Bearer ${token}`)
    }
    // JSON par défaut, sauf pour l'envoi de fichiers (FormData gère son propre type)
    if(options.body && !(options.body instanceof FormData) && !enTetes.has("Content-Type")) {
        enTetes.set("Content-Type", "application/json")
    }
    let reponse: Response
    try {
        reponse = await fetch(chemin, { ...options, headers: enTetes })
    } catch {
        throw new Error("Serveur injoignable")
    }
    if(reponse.status === 502 || reponse.status === 503 || reponse.status === 504) {
        throw new Error("Serveur injoignable")
    }
    if(reponse.status === 401) {
        effacerToken()
        throw new SessionExpireeError()
    }
    if(reponse.status === 403) {
        throw new Error("Accès refusé")
    }
    if(!reponse.ok) {
        throw new Error(await lireErreur(reponse))
    }
    return reponse
}

// Pour les routes qui renvoient du JSON
export async function appelApi<T>(chemin: string, options: RequestInit = {}): Promise<T> {
    const reponse = await envoyer(chemin, options)
    if(reponse.status === 204) {
        return undefined as T // Pas de contenu (ex : une suppression)
    }
    return (await reponse.json()) as T
}

// Pour les routes qui renvoient un fichier (photo, export)
export async function appelApiFichier(chemin: string): Promise<Blob> {
    const reponse = await envoyer(chemin)
    return reponse.blob()
}