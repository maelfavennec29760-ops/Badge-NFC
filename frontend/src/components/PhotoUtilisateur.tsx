import { useEffect, useState } from 'react'
import { appelApiFichier } from '../api/client'
import type { Utilisateur } from '../api/types'
import styles from '../styles/FicheUtilisateur.module.scss'

export default function PhotoUtilisateur({ utilisateur }: { utilisateur: Utilisateur }) {
    const { photoUrl, nom, prenom } = utilisateur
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
    }, [photoUrl])

    return adresse ? (
        <img className={styles.photo} src={adresse} alt={`Photo de ${prenom} ${nom}`} />
    ) : (
        <div className={styles.photo} aria-hidden="true">
            {nom[0]}{prenom[0]} 
        </div>
    )
}