import { appelApi } from './client'
import type { Badge, EncodageResponse, MotifBlocage } from './types'

export function bloquerBadge(id: number, motif: MotifBlocage): Promise<Badge> {
    return appelApi<Badge>(`/api/badges/${id}/bloquer`, {
        method: "PATCH",
        body: JSON.stringify({ motif })
    })
}

export function debloquerBadge(id: number): Promise<Badge> {
    return appelApi<Badge>(`/api/badges/${id}/debloquer`, {
        method: "PATCH"
    })
}

export function demanderEncodage(utilisateurId: number, passerelleId: number): Promise<EncodageResponse> {
    return appelApi<EncodageResponse>('/api/badges/encodage', {
        method: "POST",
        body: JSON.stringify({ utilisateurId, passerelleId })
    })
}