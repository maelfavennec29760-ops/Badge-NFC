import { useCallback, useRef, useEffect, useState } from "react"
import type { EvenementPassage, ResultatAcces } from './types'

const DUREE_LED = 4000 // 4 secondes

// Pour chaque svgId : le résultat si la LED est allumée, null si elle est éteinte
export type Leds = Record<string, ResultatAcces | null>

export function useLeds() {
    const [leds, setLeds] = useState<Leds>({})
    // Un minuteur par porte. useRef : le modifier ne réaffiche pas la page
    const minuteurs = useRef<Record<string, number>>({})

    const allumer = useCallback(({ svgId, resultat } : EvenementPassage) => {
        // Déjà allumé ? on annule l'exctinction prévue, pour repartir sur 4 secondes
        console.log("LED", svgId, resultat)
        window.clearTimeout(minuteurs.current[svgId])
        setLeds((prev) => ({ ...prev, [svgId]: resultat }))
        minuteurs.current[svgId] = window.setTimeout(() => {
            setLeds((prev) => ({ ...prev, [svgId]: null }))
        }, DUREE_LED)
    }, [])

    // En quittant la page, on annule tous les minuteurs
    useEffect(() => {
        const enCours = minuteurs.current
        return () => Object.values(enCours).forEach((id) => window.clearTimeout(id))
    }, [])

    return { leds, allumer }
}