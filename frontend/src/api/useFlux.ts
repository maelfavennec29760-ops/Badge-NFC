import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router'
import { appelApi, SessionExpireeError } from './client'
import type { EvenementPassage } from './types'

const DELAI_RECONNEXION = 3000 // 3 secondes

// Ecoute le flux SSE. Renvoie true quand la connexion est établie
export function useFlux(onPassage: () => void, onPointage: () => void, onDetailPassage?: (evenement: EvenementPassage) => void): boolean {
    const [connecte, setConnecte] = useState(false)
    const navigate = useNavigate()

    useEffect(() => {
        let annule = false
        let source: EventSource | null = null
        let minuteur: number | undefined
        function reessayer() {
            if(annule) return
            setConnecte(false)
            minuteur = window.setTimeout(connecter, DELAI_RECONNEXION)
        }
        async function connecter() {
            try {
                const { ticket } = await appelApi<{ ticket: string }>('/api/flux/ticket', { method: "POST" })
                if(annule) return
                source = new EventSource(`/api/flux?ticket=${ticket}`)
                source.addEventListener("connecte", () => {
                    setConnecte(true)
                    // On recharge tout : des événements ont pu être manqués pendant une coupure
                    onPassage()
                    onPointage()
                })
                source.addEventListener("passage", (message) => {
                    onPassage()
                    onDetailPassage?.(JSON.parse(message.data))
                })
                source.addEventListener("pointage", onPointage)
                source.onerror = () => {
                    source?.close()
                    reessayer()
                }
            } catch (e) {
                if(annule) return
                if(e instanceof SessionExpireeError) {
                    navigate('/connexion', { replace: true, state: { depuis: "/", message: e.message } })
                    return
                }
                reessayer()
            }
        }
        connecter()
        return () => {
            annule = true
            window.clearTimeout(minuteur)
            source?.close()
        }
    }, [navigate, onPassage, onPointage, onDetailPassage])
    return connecte
}