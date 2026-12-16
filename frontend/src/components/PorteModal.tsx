import { useState, type FormEvent } from 'react'
import { creerPorte, modifierPorte, supprimerPorte } from '../api/portes'
import type { Porte, PorteRequete, Zone } from '../api/types'
import { Trash2 } from 'lucide-react'
import Button from './Button'
import Modal from './Modal'
import styles from '../styles/RoleModal.module.scss'

type Props = {
    porte: Porte| null // null = création
    zones: Zone[]
    zoneParDefaut: number | null // La zone filtrée dans la page, déjà choisie à la création
    onFermer: () => void
    onEnregistrer: () => void 
}

export default function PorteModal({ porte, zones, zoneParDefaut, onFermer, onEnregistrer }: Props) {
    const [nom, setNom] = useState(porte?.nom ?? "")
    const [zoneId, setZoneId] = useState(String(porte?.zoneId ?? zoneParDefaut ?? ""))
    const [svgId, setSvgId] = useState(porte?.svgId ?? "")
    const [numero, setNumero] = useState(String(porte?.numero ?? ""))
    const [envoi, setEnvoi] = useState(false)
    const [erreur, setErreur] = useState<string | null>(null)

    async function enregistrer(evenement: FormEvent) {
        evenement.preventDefault()
        setEnvoi(true)
        setErreur(null)
        const requete: PorteRequete = { numero: Number(numero), nom, svgId, zoneId: Number(zoneId) }
        try {
            if(porte) {
                await modifierPorte(porte.id, requete)
            } else {
                await creerPorte(requete)
            }
            onEnregistrer()
        } catch (e) {
            setErreur(e instanceof Error ? e.message: "Erreur inattendue")
            setEnvoi(false)
        }
    }

    async function supprimer() {
        if(!porte || !window.confirm(`Supprimer la porte "${porte.nom}" ?`)) return
        setEnvoi(true)
        setErreur(null)
        try {
            await supprimerPorte(porte.id)
            onEnregistrer()
        } catch (e) {
            setErreur(e instanceof Error ? e.message: "Erreur inattendue")
            setEnvoi(false)
        }
    }

    return (
        <Modal ouverte titre={porte ? "Modifier la porte" : "Nouvelle porte"} onFermer={onFermer}
               actions={
                <>
                    {porte && (
                        <Button variante="danger" icone={Trash2} className={styles.supprimer} disabled={envoi} onClick={supprimer}>Supprimer</Button>
                    )}
                    <Button variante="secondaire" onClick={onFermer}>Annuler</Button>
                    <Button type="submit" form="form-porte" disabled={envoi}>{envoi ? "Enregistrement..." : "Enregistrer"}</Button>
                </>
               }
        >
            <form id="form-porte" className={styles.formulaire} onSubmit={enregistrer}>
                <label className={styles.champ}>
                    Numéro
                    <input type="number" min={1} step={1} value={numero} onChange={(e) => setNumero(e.target.value)} required />
                </label>
                <label className={styles.champ}>
                    Nom
                    <input value={nom} onChange={(e) => setNom(e.target.value)} required maxLength={100} />
                </label>
                <label className={styles.champ}>
                    Id sur le plan
                    <input value={svgId} onChange={(e) => setSvgId(e.target.value)} required maxLength={50} placeholder="porte-1" />
                </label>
                <label className={styles.champ}>
                    Zone
                    <select value={zoneId} onChange={(e) => setZoneId(e.target.value)} required>
                        <option value="" disabled>Choisir une zone</option>
                        {zones.map((z) => <option key={z.id} value={z.id}>{z.nom}</option>)}
                    </select>
                </label>
                {erreur && <p className={styles.erreur} role="alert">{erreur}</p>}
            </form>
        </Modal>
    )
}