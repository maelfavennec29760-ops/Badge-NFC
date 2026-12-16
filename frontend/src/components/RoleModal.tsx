import { useState, type FormEvent } from 'react'
import { creerRole, modifierRole, supprimerRole } from '../api/roles'
import type { Groupe, Role, RoleRequete, Zone } from '../api/types'
import { useApi } from '../api/useApi'
import { Trash2 } from 'lucide-react'
import Button from './Button'
import Modal from './Modal'
import styles from '../styles/RoleModal.module.scss'

type Props = {
    role: Role | null // null = création
    groupes: Groupe[]
    groupeParDefaut: number | null // Le groupe filtré dans la pagen déjà choisi à la création
    onFermer: () => void
    onEnregistrer: () => void 
}

export default function RoleModal({ role, groupes, groupeParDefaut, onFermer, onEnregistrer }: Props) {
    const { donnees: zones, erreur: erreurZones } = useApi<Zone[]>("/api/zones")
    const [nom, setNom] = useState(role?.nom ?? "")
    const [groupeId, setGroupeId] = useState(String(role?.groupeId ?? groupeParDefaut ?? ""))
    const [accesDimanche, setAccesDimanche] = useState(role?.accesDimanche ?? false)
    const [zoneIds, setZoneIds] = useState<number[]>(role?.zoneIds ?? [])
    const [envoi, setEnvoi] = useState(false)
    const [erreur, setErreur] = useState<string | null>(null)

    // Coche ou décoche une zone
    function basculerZone(id: number) {
        setZoneIds((ids) => ids.includes(id) ? ids.filter((z) => z !== id) : [...ids, id])
    }

    async function enregistrer(evenement: FormEvent) {
        evenement.preventDefault()
        setEnvoi(true)
        setErreur(null)
        const requete: RoleRequete = { nom, accesDimanche, groupeId: Number(groupeId), zoneIds }
        try {
            if(role) {
                await modifierRole(role.id, requete)
            } else {
                await creerRole(requete)
            }
            onEnregistrer()
        } catch (e) {
            setErreur(e instanceof Error ? e.message: "Erreur inattendu")
            setEnvoi(false)
        }
    }

    async function supprimer() {
        if(!role || !window.confirm(`Supprimer le rôle "${role.nom}"`)) return
        setEnvoi(true)
        setErreur(null)
        try {
            await supprimerRole(role.id)
            onEnregistrer()
        } catch (e) {
            setErreur(e instanceof Error ? e.message: "Erreur inattendue")
            setEnvoi(false)
        }
    }

    const message = erreurZones ?? erreur

    return (
        <Modal ouverte titre={role ? "Modifier le rôle" : "Nouveau rôle"} onFermer={onFermer}
               actions={
                <>
                    {role && (
                        <Button variante="danger" icone={Trash2} className={styles.supprimer} disabled={envoi} onClick={supprimer}>Supprimer</Button>
                    )}
                    <Button variante="secondaire" onClick={onFermer}>Annuler</Button>
                    <Button type="submit" form="form-role" disabled={envoi || !zones}>{envoi ? "Enregistrement..." : "Enregistrer"}</Button>
                </>
               }
        >
            <form id="form-role" className={styles.formulaire} onSubmit={enregistrer}>
                <label className={styles.champ}>
                    Nom
                    <input value={nom} onChange={(e) => setNom(e.target.value)} required maxLength={100} />
                </label>
                <label className={styles.champ}>
                    Groupe
                    <select value={groupeId} onChange={(e) => setGroupeId(e.target.value)} required>
                        <option value="" disabled>Choisir un groupe</option>
                        {groupes.map((g) => <option key={g.id} value={g.id}>{g.nom}</option>)}
                    </select>
                </label>
                <fieldset className={styles.zones}>
                    <legend>Zones autorisées</legend>
                    {zones?.map((z) => (
                        <label key={z.id} className={styles.case}>
                            <input type="checkbox" checked={zoneIds.includes(z.id)} onChange={() => basculerZone(z.id)} />
                            {z.nom}
                        </label>
                    ))}
                </fieldset>
                <label className={styles.case}>
                    <input type="checkbox" checked={accesDimanche} onChange={(e) => setAccesDimanche(e.target.checked)} />
                    Accès le dimanche
                </label>
                {message && <p className={styles.erreur} role="alert">{message}</p>}
            </form>
        </Modal>
    )
}