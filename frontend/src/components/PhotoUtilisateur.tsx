import { useEffect, useState, type ChangeEvent } from 'react'
import { appelApiFichier } from '../api/client'
import type { Utilisateur } from '../api/types'
import styles from '../styles/FicheUtilisateur.module.scss'
import { envoyerPhoto } from '../api/utilisateurs'
import { Camera } from 'lucide-react'

const TAILLE_MAX = 2 * 1024 * 1024 // 2 Mo, comme dans application.yaml

type Props = {
    utilisateur: Utilisateur
    onModifie: () => void
}

export default function PhotoUtilisateur({ utilisateur, onModifie }: Props) {
    const { photoUrl, nom, prenom } = utilisateur
    const [adresse, setAdresse] = useState<string | null>(null)
    const [version, setVersion] = useState(0)
    const [envoi, setEnvoi] = useState(false)
    const [erreur, setErreur] = useState<string | null>(null)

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

    async function changerPhoto(evenement: ChangeEvent<HTMLInputElement>) {
        const champ = evenement.target
        const fichier = champ.files?.[0]
        if(!fichier) return // L'admin à fermé la fenêtre sans choisir
        setErreur(null)
        if(fichier.size > TAILLE_MAX) {
            setErreur("La photo ne doit pas dépasser 2 Mo")
            champ.value = ""
            return
        }
        setEnvoi(true)
        try {
            await envoyerPhoto(utilisateur.id, fichier)
            setVersion((v) => v + 1)
            onModifie()
        } catch (e) {
            setErreur(e instanceof Error ? e.message: "Erreur inattendue")
        } finally {
            setEnvoi(false)
            champ.value = ""
        }
    }

    return (
        <div className={styles.blocPhoto}>
            {adresse ? (
                <img className={styles.photo} src={adresse} alt={`Photo de ${prenom} ${nom}`} />
            ) : (
                <div className={styles.photo} aria-hidden="true">
                    {nom[0]}{prenom[0]} 
                </div>
            )}
            <label className={styles.changerPhoto}>
                <Camera size={14} aria-hidden="true" />
                {envoi ? "Envoi..." : "Changer"}
                <input type="file" accept="image/jpeg,image/png" onChange={changerPhoto} disabled={envoi} />
            </label>
            {erreur && <p className={styles.erreur} role="alert">{erreur}</p>}
        </div>
    )
}