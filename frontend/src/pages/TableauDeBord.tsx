import { useApi } from '../api/useApi'
import { useFlux } from '../api/useFlux'
import type { PageResultat, Passage, Present, Utilisateur } from '../api/types'
import { formaterDateHeure, formaterHeure } from '../api/dates'
import { EmptyState, ErrorState } from '../components/States'
import Avatar from '../components/Avatar'
import PageHeader from '../components/PageHeader'
import StatusBadge from '../components/StatusBadge'
import styles from '../styles/TableauDeBord.module.scss'
import { useLeds } from '../api/useLeds'
import PlanUsine from '../components/PlanUsine'

export default function TableauDeBord() {
    const passages = useApi<PageResultat<Passage>>('/api/journal?size=10')
    const presents = useApi<Present[]>('/api/pointages/presents')
    const { donnees: utilisateurs } = useApi<Utilisateur[]>('/api/utilisateurs')
    const { leds, allumer } = useLeds()
    const connecte = useFlux({
        connecte: () => {
            passages.recharger()
            presents.recharger()
        },
        passage: (evenement) => {
            passages.recharger()
            allumer(evenement)
        },
        pointage: presents.recharger
    })
    // Le journal et les présents ne donnent que l'id : on retrouve la photo dans la liste
    function photoDe(id: number | null): string | null {
        return utilisateurs?.find((u) => u.id === id)?.photoUrl ?? null
    }

    return (
        <>
            <PageHeader titre="Tableau de bord" actions={<StatusBadge statut={connecte ? "en-ligne" : "hors-ligne"} />} />
            <section className={styles.carte}>
                <h2>Plan de l'usine</h2>
                <PlanUsine leds={leds}/>
            </section>
            <div className={styles.grille}>
                <section className={styles.carte}>
                    <h2>Présent sur le site ({presents.donnees?.length ?? 0})</h2>
                    {presents.erreur && <ErrorState message={presents.erreur} onReessayer={presents.recharger} />}
                    {presents.donnees?.length === 0 && <EmptyState message="Personne sur le site"/>}
                    <ul className={styles.liste}>
                        {presents.donnees?.map((p) => (
                            <li key={p.utilisateurId} className={styles.ligne}>
                                <Avatar nom={p.salarie} photoUrl={photoDe(p.utilisateurId)} />
                                <div className={styles.infos}>
                                    {p.salarie}
                                    <span>Depuis {formaterHeure(p.depuis)}</span>
                                </div>
                            </li>
                        ))}
                    </ul>
                </section>
                <section className={styles.carte}>
                    <h2>Derniers passages</h2>
                    {passages.erreur && <ErrorState message={passages.erreur} onReessayer={passages.recharger} />}
                    {passages.donnees?.content.length === 0 && <EmptyState message="Aucun passage" />}
                    <ul className={styles.liste}>
                        {passages.donnees?.content.map((p) => (
                            <li key={p.id} className={styles.ligne}>
                                <Avatar nom={p.utilisateurNom ?? "Inconnu"} photoUrl={photoDe(p.utilisateurId)} />
                                <div className={styles.infos}>
                                    {p.utilisateurNom ?? "Inconnu"}
                                    <span>{p.porteNom} · {formaterDateHeure(p.horodatage)}</span>
                                </div>
                                <StatusBadge statut={p.resultat === "AUTORISE" ? "autorise" : "refuse"} />
                            </li>
                        ))}
                    </ul>
                </section>
            </div>
        </>
    )
}