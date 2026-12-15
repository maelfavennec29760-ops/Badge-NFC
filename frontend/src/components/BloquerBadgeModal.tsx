import { useState } from 'react'
import { bloquerBadge } from '../api/badges'
import type { Badge, MotifBlocage } from '../api/types'
import Button from './Button'
import Modal from './Modal'
import styles from '../styles/BloquerBadgeModal.module.scss'

const MOTIFS: Record<MotifBlocage, string> = {
    "PERDU": "Badge perdu",
    "VOLE": "Badge volé",
    "DEPART": "Départ du salarié",
    "AUTRE": "Autre"
}

type Props = {
    badge: Badge
    onFermer: () => void
    onBloque: () => void        // Appelé quand le serveur a confirmé
}

export default function BloquerBadgeModal({ badge, onFermer, onBloque }: Props) {
    const [motif, setMotif] = useState<MotifBlocage>("PERDU")
    const [envoi, setEnvoi] = useState(false)
    const [erreur, setErreur] = useState<string | null>(null)

    async function confirmer() {
        setEnvoi(true)
        setErreur(null)
        try {
            await bloquerBadge(badge.id, motif)
            onBloque()
        } catch (e) {
            setErreur(e instanceof Error ? e.message : "Erreur inattendue")
            setEnvoi(false)
        }
    }

    return (
        <Modal ouverte titre="Bloquer le badge" onFermer={onFermer}
               actions={
                <>
                    <Button variante="secondaire" onClick={onFermer}>Annuler</Button>
                    <Button variante="danger" onClick={confirmer} disabled={envoi}>{envoi ? "Blocage..." : "Bloquer"}</Button>
                </>
               }
        >
            <p>La carte {badge.uidCarte} n'ouvrira plus aucune porte.</p>
            <label className={styles.champ}>
                Motif
                <select value={motif} onChange={(e) => setMotif(e.target.value as MotifBlocage)}>
                    {Object.entries(MOTIFS).map(([valeur, libelle]) => (
                        <option key={valeur} value={valeur}>{libelle}</option>
                    ))}
                </select>
            </label>
            {erreur && <p className={styles.erreur} role="alert">{erreur}</p>}
        </Modal>
    )
}