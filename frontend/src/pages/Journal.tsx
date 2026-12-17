import { useState } from 'react'
import { MOTIFS_REFUS } from '../api/libelles'
import type { PageResultat, Passage, Porte, Utilisateur } from '../api/types'
import { useApi } from '../api/useApi'
import PageHeader from '../components/PageHeader'
import { ErrorState, LoadingState } from '../components/States'
import Pagination from '../components/Pagination'
import Button from '../components/Button'
import StatusBadge from '../components/StatusBadge'
import Table, { type Colonne } from '../components/Table'
import styles from '../styles/Journal.module.scss'

// Tout est en string, comme dans les champs HTML "" = pas de filtre
type Filtres = {
    debut: string
    fin: string
    porteId: string
    utilisateurId: string
    resultat: string
}

const FILTRES_VIDES: Filtres = { debut: "", fin: "", porteId: "", utilisateurId: "", resultat: "" }

function construireChemin(filtres: Filtres, page: number): string {
    const params = new URLSearchParams()
    for(const [nom, valeur] of Object.entries(filtres)) {
        if(valeur !== "") {
            params.append(nom, String(valeur))
        }
    }
    params.append("page", String(page))
    return `/api/journal?${params}`
}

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
    const [filtres, setFiltres] = useState<Filtres>(FILTRES_VIDES)
    const [page, setPage] = useState(0)
    const { donnees, erreur, recharger } = useApi<PageResultat<Passage>>(construireChemin(filtres, page))
    const { donnees: portes } = useApi<Porte[]>('/api/portes')
    const { donnees: utilisateurs } = useApi<Utilisateur[]>('/api/utilisateurs')

    function modifierFiltre(champ: keyof Filtres, valeur: string) {
        setFiltres(filtresActuels => ({
            ...filtresActuels,
            [champ]: valeur,
        }))
        setPage(0)
    }

    function reinitialiser() {
        setFiltres(FILTRES_VIDES)
        setPage(0)
    }

    return (
        <>
            <PageHeader titre="Journal des accès" sousTitre={donnees ? `${donnees.page.totalElements} passages` : undefined} />
            <div className={styles.filtres}>
                <label className={styles.filtre}>
                    Du
                    <input type="date" value={filtres.debut} max={filtres.fin} onChange={(e) => modifierFiltre("debut", e.target.value)} />
                </label>
                <label className={styles.filtre}>
                    Au
                    <input type="date" value={filtres.fin} min={filtres.debut} onChange={(e) => modifierFiltre("fin", e.target.value)}/>
                </label>
                <label className={styles.filtre}>
                    Porte
                    <select value={filtres.porteId} onChange={(e) => modifierFiltre("porteId", e.target.value)}>
                        <option value="">Toutes</option>
                        {portes?.map((p) => <option key={p.id} value={p.id}>{p.nom}</option>)}
                    </select>
                </label>
                <label className={styles.filtre}>
                    Salarié
                    <select value={filtres.utilisateurId} className={filtres.utilisateurId} onChange={(e) => modifierFiltre("utilisateurId", e.target.value)}>
                        <option value="">Tous</option>
                        {utilisateurs?.map((u) => (
                            <option key={u.id} value={u.id}>{u.nom} {u.prenom}</option>
                        ))}
                    </select>
                </label>
                <label className={styles.filtre}>
                    Résultat
                    <select value={filtres.resultat} onChange={(e) => modifierFiltre("resultat", e.target.value)}>
                        <option value="">Tous</option>
                        <option value="AUTORISE">Autorisé</option>
                        <option value="REFUSE">Refusé</option>
                    </select>
                </label>
                <Button variante="secondaire" onClick={reinitialiser}>Réinitialiser</Button>
            </div>
            {erreur && <ErrorState message={erreur} onReessayer={recharger} />}
            {!erreur && !donnees && <LoadingState />}
            {donnees && (
                <>
                    <Table colonnes={COLONNES} lignes={donnees.content} cleLigne={(p) => p.id} messageVide="Aucun passage enregistré" />
                    <Pagination page={page} totalPages={donnees.page.totalPages} onChanger={setPage}/>
                </>
            )}
        </>
    )
}