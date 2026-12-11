import { useCallback, useEffect, useState } from 'react'
import { useLocation, useNavigate } from 'react-router'
import { appelApi, SessionExpireeError } from './client'

// Charge les données d'une route GET. chemin = null : on n'appelle rien (pas encore prêt)
export function useApi<T>(chemin: string | null) {
    const [donnees, setDonnees] = useState<T | null>(null)
    const [erreur, setErreur] = useState<string | null>(null)
    const [chargement, setChargement] = useState(chemin !== null)
    const [version, setVersion] = useState(0)
    const navigate = useNavigate()
    const { pathname } = useLocation()

    useEffect(() => {
        if(chemin === null) {
            return
        }
        let annule = false
        setChargement(true)
        setErreur(null)
        appelApi<T>(chemin)
            .then((resultat) => {
                if(!annule) setDonnees(resultat)
            })
            .catch((e: unknown) => {
                if(annule) return
                if(e instanceof SessionExpireeError) {
                    navigate('/connexion', { replace: true, state: { depuis: pathname, message: e.message } })
                    return
                }
                setErreur(e instanceof Error ? e.message : "Erreur inattentdue")
            })
            .finally(() => {
                if(!annule) setChargement(false)
            })
        // Si le composant disparaît ou si le chemin change avant la réponse, on ignore l'ancienne réponse
        return () => {
            annule = true
        }
    }, [chemin, version, navigate, pathname])

    // Pour relancer l'appel (après un ajout, une suppression)
    const recharger = useCallback(() => setVersion((v) => v + 1), [])
    
    return { donnees, erreur, chargement, recharger }
}