import { useApi } from '../api/useApi'
import type { Badge, Utilisateur } from '../api/types'
import { ErrorState, LoadingState } from './States'
import styles from '../styles/FicheUtilisateur.module.scss'
import PhotoUtilisateur from './PhotoUtilisateur'
import { useState } from 'react'
import { Ban } from 'lucide-react'
import BloquerBadgeModal from './BloquerBadgeModal'
import Button from './Button'

type Props = {
    utilisateur: Utilisateur
    onModifie: () => void // Prévient la page que les données ont changé
}

// "2026-12-03T10:37:06Z" → "03/12/2026"
function formaterDate(iso: string): string {
    return new Date(iso).toLocaleDateString("fr-FR")
}

export default function FicheUtilisateur({ utilisateur, onModifie }: Props) {
    const { donnees: badges, erreur, recharger } = useApi<Badge[]>(`/api/badges?utilisateurId=${utilisateur.id}`)
    const badgeActif = badges?.find((b) => b.statut === "ACTIF")
    const [modaleOuverte, setModaleOuverte] = useState(false)

    function apresBlocage() {
        setModaleOuverte(false)
        recharger()
        onModifie()
    }

    return (
        
        <section className={styles.fiche} aria-label="Fiche du salarié">
            <div className={styles.identite}>
                <PhotoUtilisateur key={utilisateur.id} utilisateur={utilisateur}/>
                <div>
                    <h2>{utilisateur.nom} {utilisateur.prenom}</h2>
                    <p>{utilisateur.matricule} · {utilisateur.service ?? "Sans service"}</p>
                </div>
            </div>
            {erreur && <ErrorState message={erreur} onReessayer={recharger} />}
            {!erreur && !badges && <LoadingState />}
            {badges && (
                <dl className={styles.infos}>
                    <div><dt>Rôle</dt><dd>{utilisateur.roleNom}</dd></div>
                    <div><dt>Compte</dt><dd>{utilisateur.actif ? "Actif" : "Désactivé"}</dd></div>
                    <div><dt>Carte</dt><dd>{badgeActif?.uidCarte ?? "-"}</dd></div>
                    <div><dt>Encodé le</dt><dd>{badgeActif ? formaterDate(badgeActif.encodeLe) : "-"}</dd></div>
                </dl>
            )}
            {badgeActif && (
                <div className={styles.actions}>
                    <Button variante="danger" icone={Ban} onClick={() => setModaleOuverte(true)}>
                        Bloquer le badge
                    </Button>
                </div>
            )}
            {modaleOuverte && badgeActif && (
                <BloquerBadgeModal badge={badgeActif} onFermer={() => setModaleOuverte(false)} onBloque={apresBlocage}/>
            )}
        </section>
    )
}