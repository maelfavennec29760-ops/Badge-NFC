import { appelApi } from './client'
import type { Zone } from './types'

export function creerZone(nom: string): Promise<Zone> {
    return appelApi<Zone>("/api/zones", {
        method: "POST",
        body: JSON.stringify({ nom })
    })
}

export function modifierZone(zoneId: number, nom: string): Promise<Zone> {
    return appelApi<Zone>(`/api/zones/${zoneId}`, {
        method: "PUT",
        body: JSON.stringify({ nom })
    })
}

export function supprimerZone(zoneId: number): Promise<void> {
    return appelApi<void>(`/api/zones/${zoneId}`, {
        method: "DELETE"
    })
}