import { appelApi } from './client'
import type { Porte, PorteRequete } from './types'

export function creerPorte(requete: PorteRequete): Promise<Porte> {
    return appelApi<Porte>("/api/portes", {
        method: "POST",
        body: JSON.stringify(requete)
    })
}

export function modifierPorte(porteId: number, requete: PorteRequete): Promise<Porte> {
    return appelApi<Porte>(`/api/portes/${porteId}`, {
        method: "PUT",
        body: JSON.stringify(requete)
    })
}

export function supprimerPorte(porteId: number): Promise<void> {
    return appelApi<void>(`/api/portes/${porteId}`, {
        method: "DELETE"
    })
}