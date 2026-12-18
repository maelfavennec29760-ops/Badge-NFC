import { useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router'
import { appelApi, SessionExpireeError } from './client'
import type { EvenementEncodage, EvenementPassage } from './types'

const DELAI_RECONNEXION = 3000 // 3 secondes

// Chaque page ne donne que les evenements qui l'intéressent
export type Ecouteurs = {
    connecte?: () => void // A chaque (re)connexion : recharger ce qui a pu être manqué
    passage?: (evenement: EvenementPassage) => void
    pointage?: () => void
    encodage?: (evenement: EvenementEncodage) => void
}

// Ecoute le flux SSE. Renvoie true quand la connexion est établie
export function useFlux(ecouteurs: Ecouteurs): boolean {
    const [connecte, setConnecte] = useState(false)
    const navigate = useNavigate()

    // Les écouteurs changent à chanque rendu : on garde toujours les derniers dans une ref, pour ne pas fermer et rouvrir la connexion à chaque fois
    const ref = useRef(ecouteurs)
    useEffect(() => {
        ref.current = ecouteurs
    })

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
                    ref.current.connecte?.()
                })
                source.addEventListener("passage", (message) => ref.current.passage?.(JSON.parse(message.data)))
                source.addEventListener("pointage", () => ref.current.pointage?.())
                source.addEventListener("encodage", (message) => ref.current.encodage?.(JSON.parse(message.data)))
                source.onerror = () => {
                    source?.close()
                    reessayer()
                }
            } catch (e) {
                if(annule) return
                if(e instanceof SessionExpireeError) {
                    navigate('/connexion', { replace: true, state: { depuis: window.location.pathname, message: e.message } })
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
    }, [navigate])
    return connecte
}