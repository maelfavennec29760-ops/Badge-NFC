import { useState, type FormEvent } from 'react'
import { Trash2 } from 'lucide-react'
import { creerZone, modifierZone, supprimerZone } from '../api/zones'
import type { Zone } from '../api/types'
import Button from './Button'
import Modal from './Modal'
import styles from '../styles/RoleModal.module.scss' // Même style que la modale des rôles

type Props = {
    zone: Zone | null // null = création
    nbPortes: number // Une zone qui contient des portes ne peut être supprimé
    onFermer: () => void
    onEnregistrer: () => void
    onSupprimer: () => void
}

export default function ZoneModal({ zone, nbPortes, onFermer, onEnregistrer, onSupprimer }: Props) {
    const [nom, setNom] = useState(zone?.nom ?? "")
    const [envoi, setEnvoi] = useState(false)
    const [erreur, setErreur] = useState<string | null>(null)

    async function enregistrer(evenement: FormEvent) {
        evenement.preventDefault()
        setEnvoi(true)
        setErreur(null)
        try {
            if(zone) {
                await modifierZone(zone.id, nom)
            } else {
                await creerZone(nom)
            }
            onEnregistrer()
        } catch (e) {
            setErreur(e instanceof Error ? e.message: "Erreur inattendue")
            setEnvoi(false)
        }
    }

    async function supprimer() {
        // Pas de zone, ou l'utilisateur cliquer sur Annuler : on s'arrête
        if(!zone || !window.confirm(`Supprimer la zone "${zone.nom}" ?`)) return
        setEnvoi(true)
        setErreur(null)
        try {
            await supprimerZone(zone.id)
            onSupprimer()
        } catch (e) {
            setErreur(e instanceof Error ? e.message: "Erreur inattendue")
            setEnvoi(false)
        }
    }

    return (
        <Modal ouverte titre={zone ? "Modifier la zone" : "Nouvelle zone"} onFermer={onFermer}
               actions= {
                <>
                    {zone && (
                        <Button variante="danger" icone={Trash2} className={styles.supprimer} disabled={envoi || nbPortes > 0}
                            onClick={supprimer}>Supprimer</Button>
                    )}
                    <Button variante="secondaire" onClick={onFermer}>Annuler</Button>
                    <Button type="submit" form="form-zone" disabled={envoi}>{envoi ? "Enregistrement..." : "Enregistrer"}</Button>
                </>
               }
        >
            <form id="form-zone" className={styles.formulaire} onSubmit={enregistrer}>
                <label className={styles.champ}>
                    Nom
                    <input value={nom} onChange={(e) => setNom(e.target.value)} required maxLength={100} />
                </label>
                {nbPortes > 0 && <p className={styles.aide}>Pour supprimer cette zone, déplacez ou supprimez d'abord ses portes.</p>}
                {erreur && <p className={styles.erreur} role="alert">{erreur}</p>}
            </form>
        </Modal>
    )
}