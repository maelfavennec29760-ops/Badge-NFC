import { useCallback, useEffect, useState } from 'react'
import { useLocation, useNavigate } from 'react-router'
import { appelApi, SessionExpireeError } from './client'

// La dernière réponse reçu, avec la demande à laquelle elle correspond
type Resultat<T> = {
    chemin: string
    version: number
    donnees: T | null
    erreur: string | null 
}

// Charge les données d'une route GET. chemin = null : on n'appelle rien (pas encore prêt)
export function useApi<T>(chemin: string | null) {
    const [resultat, setResultat] = useState<Resultat<T> | null>(null)
    const [version, setVersion] = useState(0)
    const navigate = useNavigate()
    const { pathname } = useLocation()

    useEffect(() => {
        if(chemin === null) {
            return
        }
        let annule = false
        appelApi<T>(chemin)
            .then((donnees) => {
                if(!annule) setResultat({ chemin, version, donnees, erreur: null })
            })
            .catch((e: unknown) => {
                if(annule) return
                if(e instanceof SessionExpireeError) {
                    navigate('/connexion', { replace: true, state: { depuis: pathname, message: e.message } })
                    return
                }
                const erreur = e instanceof Error ? e.message : "Erreur inattendue"
                setResultat({ chemin, version, donnees: null, erreur })
            })
        // Si le composant disparaît ou si le chemin change avant la réponse, on ignore l'ancienne réponse
        return () => {
            annule = true
        }
    }, [chemin, version, navigate, pathname])

    // Pour relancer l'appel (après un ajout, une suppression)
    const recharger = useCallback(() => setVersion((v) => v + 1), [])
    
    const memeChemin = resultat !== null && resultat.chemin === chemin
    const aJour = memeChemin && resultat.version === version
    return {
        donnees: memeChemin ? resultat.donnees : null, // Gardé pendant un rechargement
        erreur: aJour ? resultat.erreur : null,
        chargement: chemin !== null && !aJour,
        recharger
    }
}