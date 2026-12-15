import { useState, type FormEvent } from 'react'
import type { Role, Utilisateur, UtilisateurRequete } from '../api/types'
import { useApi } from '../api/useApi'
import { creerUtilisateur, modifierUtilisateur } from '../api/utilisateurs'
import Button from './Button'
import Modal from './Modal'
import styles from '../styles/UtilisateurModal.module.scss'

type Props = {
    utilisateur: Utilisateur | null // null = création
    onFermer: () => void
    onEnregistrer: (utilisateur: Utilisateur) => void
}

export default function UtilisateurModal({ utilisateur, onFermer, onEnregistrer }: Props) {
    const { donnees: roles, erreur: erreurRoles } = useApi<Role[]>("/api/roles")
    const [matricule, setMatricule] = useState(utilisateur?.matricule ?? "")
    const [nom, setNom] = useState(utilisateur?.nom ?? "")
    const [prenom, setPrenom] = useState(utilisateur?.prenom ?? "")
    const [service, setService] = useState(utilisateur?.service ?? "")
    // Un <select> travaille avec du texte : on convertit en nombre à l'envoi
    const [roleId, setRoleId] = useState(utilisateur ? String(utilisateur.roleId) : "")
    const [envoi, setEnvoi] = useState(false)
    const [erreur, setErreur] = useState<string | null>(null)

    async function enregistrer(evenement: FormEvent) {
        evenement.preventDefault()
        setEnvoi(true)
        setErreur(null)
        const requete: UtilisateurRequete = {
            matricule,
            nom,
            prenom,
            service: service.trim() || null, // Champ vide -> null
            roleId: Number(roleId)
        }
        try {
            const resultat = utilisateur
                ? await modifierUtilisateur(utilisateur.id, requete)
                : await creerUtilisateur(requete)
            onEnregistrer(resultat)
        } catch (e) {
            setErreur(e instanceof Error ? e.message: "Erreur inattendue")
            setEnvoi(false)
        }
    }

    const message = erreurRoles ?? erreur

    return (
        <Modal ouverte titre={utilisateur ? "Modifier l'utilisateur" : "Nouvel utilisateur"} onFermer={onFermer}
               actions={
                <>
                    <Button variante="secondaire" onClick={onFermer}>Annuler</Button>
                    <Button type="submit" form="form-utilisateur" disabled={envoi || !roles}>
                        {envoi ? "Enregistrement..." : "Enregistrer"}
                    </Button>
                </>
               }
        >
            <form id="form-utilisateur" className={styles.formulaire} onSubmit={enregistrer}>
                <label>
                    Nom
                    <input value={nom} onChange={(e) => setNom(e.target.value)} required maxLength={100} />
                </label>
                <label>
                    Prenom
                    <input value={prenom} onChange={(e) => setPrenom(e.target.value)} required maxLength={100} />
                </label>
                <label>
                    Matricule
                    <input value={matricule} onChange={(e) => setMatricule(e.target.value)} required maxLength={50} />
                </label>
                <label>
                    Service
                    <input value={service} onChange={(e) => setService(e.target.value)} maxLength={100} />
                </label>
                <label className={styles.large}>
                    Rôle
                    <select value={roleId} onChange={(e) => setRoleId(e.target.value)} required>
                        <option value="" disabled>Choisir un rôle</option>
                        {roles?.map((r) => <option key={r.id} value={r.id}>{r.nom}</option>)}
                    </select>
                </label>
                {message && <p className={styles.erreur} role="alert">{message}</p>}
            </form>
        </Modal>
    )
}