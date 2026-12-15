import { useState } from 'react'
import { X } from 'lucide-react'
import type { Porte, Utilisateur } from '../api/types'
import { useApi } from '../api/useApi'
import { ajouterPorte, retirerPorte } from '../api/utilisateurs'
import styles from '../styles/PortesException.module.scss'

type Props = {
    utilisateur: Utilisateur
    onModifie: () => void
}

export default function PortesException({ utilisateur, onModifie }: Props) {
    const { donnees: portes, erreur } = useApi<Porte[]>('/api/portes')
    const [envoi, setEnvoi] = useState(false)
    const [erreurAction, setErreurAction] = useState<string | null>(null)

    const ids = utilisateur.portesEnExceptionIds
    const accordees: Porte[] = (portes ?? []).filter((p) => ids.includes(p.id))
    const disponibles: Porte[] = (portes ?? []).filter((p) => !ids.includes(p.id))

    // Ajouter ou retirer, c'est la même mécanique : on reçoit l'action à exécuter
    async function executer(action: () => Promise<Utilisateur>) {
        setEnvoi(true)
        setErreurAction(null)
        try {
            await action()
            onModifie()
        } catch (e) {
            setErreurAction(e instanceof Error ? e.message: "Erreur inattendue")
        } finally {
            setEnvoi(false)
        }
    }

    const message = erreur ?? erreurAction

    return (
        <div className={styles.bloc}>
            <h3>Portes en exception</h3>
            {portes && accordees.length === 0 && (
                <p className={styles.vide}>Aucune : seulement les portes de son rôle</p>
            )}
            <ul className={styles.portes}>
                {accordees.map((p) => (
                    <li key={p.id}>
                        {p.nom}
                        <button type="button" disabled={envoi} aria-label={`Retirer ${p.nom}`} onClick={() => executer(() => retirerPorte(utilisateur.id, p.id))}>
                            <X size={14} aria-hidden="true"/>
                        </button>
                    </li>
                ))}
            </ul>
            {disponibles.length > 0 && (
                <select value="" disabled={envoi} aria-label="Ajouter une porte" onChange={(e) => {
                    const porteId = Number(e.target.value)
                    executer(() => ajouterPorte(utilisateur.id, porteId))
                }}>
                    <option value="" disabled>+ Ajouter une porte</option>
                    {disponibles.map((p) => <option key={p.id} value={p.id}>{p.nom}</option>)}
                </select>
            )}
            {message && <p className={styles.erreur} role="alert">{message}</p>}
        </div>
    )
}