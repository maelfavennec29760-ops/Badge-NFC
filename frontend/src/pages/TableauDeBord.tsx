import { useApi } from '../api/useApi'
import { useFlux } from '../api/useFlux'
import type { PageResultat, Passage, Present } from '../api/types'
import PageHeader from '../components/PageHeader'
import StatusBadge from '../components/StatusBadge'

export default function TableauDeBord() {
    const passages = useApi<PageResultat<Passage>>('/api/journal?size=10')
    const presents = useApi<Present[]>('/api/pointages/presents')
    const connecte = useFlux(passages.recharger, presents.recharger)

    return (
        <>
            <PageHeader titre="Tableau de bord" actions={<StatusBadge statut={connecte ? "en-ligne" : "hors-ligne"} />} />
            <pre>{JSON.stringify(passages.donnees?.content[0], null, 2)}</pre>
            <pre>{JSON.stringify(presents.donnees, null, 2)}</pre>
        </>
    )
}