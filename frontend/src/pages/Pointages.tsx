import { useState } from 'react'
import { formaterDuree, enMinutes } from '../api/durees'
import type { BilanSemaine, Utilisateur, BilanJour, SessionTravail } from '../api/types'
import { useApi } from '../api/useApi'
import { EmptyState, ErrorState, LoadingState } from '../components/States'
import { telechargerFichier } from '../api/telechargement'
import Table, { type Colonne } from '../components/Table'
import StatusBadge from '../components/StatusBadge'
import PageHeader from '../components/PageHeader'
import Button from '../components/Button'
import filtreStyles from '../styles/Journal.module.scss'
import styles from '../styles/Pointages.module.scss'
import { Download } from 'lucide-react'

// Aujourd'hui au format "2026-12-17" (le format suédois est le même que celui du back)
function aujourdhui(): string {
    return new Date().toLocaleDateString("sv-SE")
}

// "2026-12-07" -> "lundi 07/12"
function formaterJour(jour: string): string {
    return new Date(`${jour}T00:00`).toLocaleDateString("fr-FR", { weekday: "long", day: "2-digit", month: "2-digit" })
}

// "2026-12-07T08:12:00Z" -> "09:12"
function formaterHeure(iso: string): string {
    return new Date(iso).toLocaleTimeString("fr-FR", { hour: "2-digit", minute: "2-digit" })
}

function LigneSession({ session }: { session: SessionTravail }) {
    return (
        <div className={styles.session}>
            <span>
                {formaterHeure(session.entree)} → {session.sortie ? formaterHeure(session.sortie) : "?"}
            </span>
            {session.statut === "OUBLI" && <StatusBadge statut="oubli"/>}
            {session.statut === "EN_COURS" && <StatusBadge statut="en-cours"/>}
        </div>
    )
}

const COLONNES: Colonne<BilanJour>[] = [
    {cle: "jour", titre: "Jour", rendu: (j) => formaterJour(j.jour)},
    {cle: "sessions", titre: "Session", rendu: (j) => (
        <div className={styles.sessions}>
            {j.sessions.map((s) => <LigneSession key={s.entree} session={s}/>)}
        </div>
    )},
    {cle: "heures", titre: "Heures", rendu: (j) => formaterDuree(j.heures)},
    {cle: "ecart", titre: "Écart", rendu: (j) => formaterDuree(j.ecart)},
    {cle: "Retard", titre: "Retard", rendu: (j) => enMinutes(j.retard) > 0 ? <span className={styles.alerte}>{formaterDuree(j.retard)}</span> : "-"}
]
 
export default function Pointages() {
    const [utilisateurId, setUtilisateurId] = useState("")
    const [date, setDate] = useState(aujourdhui)
    const [exportEnCours, setExportEnCours] = useState(false)
    const [erreurExport, setErreurExport] = useState<string | null>(null)

    const { donnees: utilisateurs } = useApi<Utilisateur[]>('/api/utilisateurs')

    const cheminBilan = utilisateurId && date ? `/api/pointages/bilan-semaine?utilisateurId=${utilisateurId}&date=${date}` : null
    const { donnees: bilan, erreur, recharger } = useApi<BilanSemaine>(cheminBilan)

    async function exporter(format: "csv" | "xlsx") {
        if(!bilan) return
        setExportEnCours(true)
        setErreurExport(null)
        const chemin = `/api/pointages/bilan-semaine/export.${format}?utilisateurId=${utilisateurId}&date=${date}`
        const nomFichier = `pointages-${utilisateurId}-${bilan.lundi}.${format}`
        try {
            await telechargerFichier(chemin, nomFichier)
        } catch (e) {
            setErreurExport(e instanceof Error ? e.message: "Erreur inattendue")
        } finally {
            setExportEnCours(false)
        }
    }

    return (
        <>
            <PageHeader titre="Pointages" actions= {
                <>
                    <Button variante="secondaire" icone={Download} disabled={!bilan || exportEnCours} onClick={() => exporter("csv")}>CSV</Button>
                    <Button variante="secondaire" icone={Download} disabled={!bilan || exportEnCours} onClick={() => exporter("xlsx")}>Excel</Button>
                </>
            } />
            {erreurExport && <ErrorState message={erreurExport}/>}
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
                <>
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
                    <Table lignes={bilan.jours} colonnes={COLONNES} cleLigne={(j) => j.jour} messageVide="Aucun pointage cette semaine" />
                </>
            )}
        </>
    )
}