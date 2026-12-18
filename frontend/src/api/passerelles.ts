import { appelApi } from './client'
import type { Passerelle } from './types'

export function listerPasserellesConnectees(): Promise<Passerelle[]> {
    return appelApi<Passerelle[]>('/api/passerelles/connectees', {
        method: "GET"
    })
}