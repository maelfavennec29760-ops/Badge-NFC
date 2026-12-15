import { appelApi } from './client'
import type { Badge, MotifBlocage } from './types'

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