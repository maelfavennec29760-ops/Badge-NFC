import { useState, type FormEvent } from 'react'
import { Trash2 } from 'lucide-react'
import { creerGroupe, modifierGroupe, supprimerGroupe } from '../api/groupes'
import type { Groupe } from '../api/types'
import Button from './Button'
import Modal from './Modal'
import styles from '../styles/RoleModal.module.scss' // Même style que la modale des rôles

type Props = {
    groupe: Groupe | null // null = création
    nbRoles: number // Un groupe qui contient des rôles ne peut être supprimé
    onFermer: () => void
    onEnregistrer: () => void
    onSupprimer: () => void
}

export default function GroupeModal({ groupe, nbRoles, onFermer, onEnregistrer, onSupprimer }: Props) {
    const [nom, setNom] = useState(groupe?.nom ?? "")
    const [envoi, setEnvoi] = useState(false)
    const [erreur, setErreur] = useState<string | null>(null)

    async function enregistrer(evenement: FormEvent) {
        evenement.preventDefault()
        setEnvoi(true)
        setErreur(null)
        try {
            if(groupe) {
                await modifierGroupe(groupe.id, nom)
            } else {
                await creerGroupe(nom)
            }
            onEnregistrer()
        } catch (e) {
            setErreur(e instanceof Error ? e.message: "Erreur inattendue")
            setEnvoi(false)
        }
    }

    async function supprimer() {
        // Pas de groupe, ou l'utilisateur cliquer sur Annuler : on s'arrête
        if(!groupe || !window.confirm(`Supprimer le groupe "${groupe.nom}" ?`)) return
        setEnvoi(true)
        setErreur(null)
        try {
            await supprimerGroupe(groupe.id)
            onSupprimer()
        } catch (e) {
            setErreur(e instanceof Error ? e.message: "Erreur inattendue")
            setEnvoi(false)
        }
    }

    return (
        <Modal ouverte titre={groupe ? "Modifier le groupe" : "Nouveau groupe"} onFermer={onFermer}
               actions= {
                <>
                    {groupe && (
                        <Button variante="danger" icone={Trash2} className={styles.supprimer} disabled={envoi || nbRoles > 0}
                            onClick={supprimer}>Supprimer</Button>
                    )}
                    <Button variante="secondaire" onClick={onFermer}>Annuler</Button>
                    <Button type="submit" form="form-groupe" disabled={envoi}>{envoi ? "Enregistrement..." : "Enregistrer"}</Button>
                </>
               }
        >
            <form id="form-groupe" className={styles.formulaire} onSubmit={enregistrer}>
                <label className={styles.champ}>
                    Nom
                    <input value={nom} onChange={(e) => setNom(e.target.value)} required maxLength={100} />
                </label>
                {nbRoles > 0 && <p className={styles.aide}>Pour supprimer ce groupe, déplacez ou supprimez d'abord ses rôles.</p>}
                {erreur && <p className={styles.erreur} role="alert">{erreur}</p>}
            </form>
        </Modal>
    )
}