import { useEffect, useState } from 'react'
import { appelApiFichier } from './client'

// Charge une photo protégée par le token. Renvoie son adresse locale, ou null
// Changer version force le rechargement (après l'envoi d'une nouvelle photo)
export function usePhoto(photoUrl: string | null, version = 0): string | null {
    const [adresse, setAdresse] = useState<string | null>(null)
    useEffect(() => {
        if(!photoUrl) return
        let annule = false
        let adresseLocale: string | null = null
        appelApiFichier(photoUrl)
            .then((fichier) => {
                if(annule) return
                adresseLocale = URL.createObjectURL(fichier)
                setAdresse(adresseLocale)
            })
            .catch (() => {
                // Photo illisible : on garde simplement les initiales
            })
        return () => {
            annule = true
            // Libère la mémoire occupé par la photo
            if(adresseLocale) URL.revokeObjectURL(adresseLocale)
        }
    }, [photoUrl, version])
    return adresse
}