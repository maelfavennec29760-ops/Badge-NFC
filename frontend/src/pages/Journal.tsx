import { MOTIFS_REFUS } from '../api/libelles'
import type { PageResultat, Passage } from '../api/types'
import { useApi } from '../api/useApi'
import PageHeader from '../components/PageHeader'
import { ErrorState, LoadingState } from '../components/States'
import StatusBadge from '../components/StatusBadge'
import Table, { type Colonne } from '../components/Table'
import styles from '../styles/Journal.module.scss'

// "2026-12-16T09:19:10Z" -> "16/12/2026 10:19:10", à l'heure de l'ordinateur
function formaterDateHeure(iso: string): string {
    return new Date(iso).toLocaleString("fr-FR", { dateStyle: "short", timeStyle: "medium" })
}

const COLONNES: Colonne<Passage>[] = [
    {cle: "date", titre: "Date et heure", largeur: "180px", rendu: (p) => formaterDateHeure(p.horodatage)},
    {cle: "resultat", titre: "Résultat", rendu: (p) => (
        <div className={styles.pastilles}>
            <StatusBadge statut={p.resultat === "AUTORISE" ? "autorise" : "refuse"} />
            {p.horsLigne && <StatusBadge statut="hors-ligne" />}
        </div>
    )},
    {cle: "salarie", titre: "Salarié", rendu: (p) => p.utilisateurNom ?? "Inconnu"},
    {cle: "porte", titre: "Porte", rendu: (p) => p.porteNom},
    {cle: "motif", titre: "Motif du refus", rendu: (p) => p.motif ? MOTIFS_REFUS[p.motif] : "-"}
]

export default function Journal() {
    const { donnees, erreur, recharger } = useApi<PageResultat<Passage>>('/api/journal')
    return (
        <>
            <PageHeader titre="Journal des accès" sousTitre={donnees ? `${donnees.page.totalElements} passages` : undefined} />
            {erreur && <ErrorState message={erreur} onReessayer={recharger} />}
            {!erreur && !donnees && <LoadingState />}
            {donnees && (
                <Table colonnes={COLONNES} lignes={donnees.content} cleLigne={(p) => p.id} messageVide="Aucun passage enregistré" />
            )}
        </>
    )
}