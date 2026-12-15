import { useApi } from '../api/useApi'
import type { Badge, Utilisateur } from '../api/types'
import { ErrorState, LoadingState } from './States'
import styles from '../styles/FicheUtilisateur.module.scss'

// "2026-12-03T10:37:06Z" → "03/12/2026"
function formaterDate(iso: string): string {
    return new Date(iso).toLocaleDateString("fr-FR")
}

export default function FicheUtilisateur({ utilisateur }: { utilisateur: Utilisateur }) {
    const { donnees: badges, erreur, recharger } = useApi<Badge[]>(`/api/badges?utilisateurId=${utilisateur.id}`)

    const badgeActif = badges?.find((b) => b.statut === "ACTIF")

    return (
        <section className={styles.fiche} aria-label="Fiche du salarié">
            <div className={styles.identite}>
                <div className={styles.photo} aria-hidden="true">
                    {utilisateur.nom[0]}{utilisateur.prenom[0]}
                </div>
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
        </section>
    )
}