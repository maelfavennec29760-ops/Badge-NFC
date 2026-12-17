import { useState } from 'react'
import { formaterDuree } from '../api/durees'
import type { BilanSemaine, Utilisateur } from '../api/types'
import { useApi } from '../api/useApi'
import PageHeader from '../components/PageHeader'
import { EmptyState, ErrorState, LoadingState } from '../components/States'
import filtreStyles from '../styles/Journal.module.scss'
import styles from '../styles/Pointages.module.scss'

// Aujourd'hui au format "2026-12-17" (le format suédois est le même que celui du back)
function aujourdhui(): string {
    return new Date().toLocaleDateString("sv-SE")
}

export default function Pointages() {
    const [utilisateurId, setUtilisateurId] = useState("")
    const [date, setDate] = useState(aujourdhui)
    const { donnees: utilisateurs } = useApi<Utilisateur[]>('/api/utilisateurs')

    const cheminBilan = utilisateurId && date ? `/api/pointages/bilan-semaine?utilisateurId=${utilisateurId}&date=${date}` : null
    const { donnees: bilan, erreur, recharger } = useApi<BilanSemaine>(cheminBilan)

    return (
        <>
            <PageHeader titre="Pointages" />
            <div className={filtreStyles.filtres}>
                <label className={filtreStyles.filtre}>
                    Salarié
                    <select value={utilisateurId} onChange={(e) => setUtilisateurId(e.target.value)}>
                        <option value="">Choisir un salarié</option>
                        {utilisateurs?.map((u) => (
                            <option key={u.id} value={u.id}>{u.nom} {u.prenom}</option>
                        ))}
                    </select>
                </label>
                <label className={filtreStyles.filtre}>
                    Semaine du
                    <input type="date" value={date} onChange={(e) => setDate(e.target.value)} />
                </label>
            </div>
            {!cheminBilan && <EmptyState message="Choisissez un salarié et une date" />}
            {erreur && <ErrorState message={erreur} onReessayer={recharger} />}
            {cheminBilan && !erreur && !bilan && <LoadingState />}
            {bilan && (
                <div className={styles.totaux}>
                    <div className={styles.total}>
                        Heures de la semaine
                        <strong>{formaterDuree(bilan.heures)}</strong>
                    </div>
                    <div className={styles.total}>
                        Heures supplémentaires
                        <strong>{formaterDuree(bilan.heuresSupplementaires)}</strong>
                    </div>
                </div>
            )}
        </>
    )
}