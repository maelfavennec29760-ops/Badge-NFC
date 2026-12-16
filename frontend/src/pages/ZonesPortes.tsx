import { useState } from 'react'
import type { Porte, Zone } from '../api/types'
import { useApi } from '../api/useApi'
import Table, { type Colonne } from '../components/Table'
import PageHeader from '../components/PageHeader'
import { ErrorState, LoadingState } from '../components/States'
import styles from '../styles/ZonesPortes.module.scss'
import { Plus } from 'lucide-react'
import Button from '../components/Button'
import ZoneModal from '../components/ZoneModal'
import PorteModal from '../components/PorteModal'

const COLONNES_PORTES: Colonne<Porte>[] = [
    {cle: "numero", titre: "N°", largeur: "70px", rendu: (p) => p.numero},
    {cle: "nom", titre: "Porte", rendu: (p) => p.nom},
    {cle: "zone", titre: "Zone", rendu: (p) => p.zoneNom},
    {cle: "svgId", titre: "Id Plan", rendu: (p) => p.svgId}
]

export default function ZonesPortes() {
    const zones = useApi<Zone[]>('/api/zones') // L'API renvoie une liste
    const portes = useApi<Porte[]>('/api/portes')
    const [idZone, setIdZone] = useState<number | null>(null)
    const [modaleZone, setModaleZone] = useState<{ zone: Zone | null } | null>(null)
    const [modalePorte, setModalePorte] = useState<{ porte: Porte | null} | null>(null)

    const listePortes = portes.donnees ?? []

    const colonnesZones: Colonne<Zone>[] = [
        {cle: "zone", titre: "Zone", rendu: (z) => z.nom},
        {cle: "portes", titre: "Portes", largeur: "90px", rendu: (z) => listePortes.filter((p) => p.zoneId === z.id).length}
    ]

    const portesVisibles: Porte[] = idZone === null
        ? listePortes
        : listePortes.filter((porte) => porte.zoneId === idZone)

    const zoneChoisie = zones.donnees?.find((z) => z.id === idZone) ?? null

    function choisirZone(zone: Zone) {
        setIdZone((prevId) => (prevId === zone.id ? null : zone.id))
    }

    function toutRecharger() {
        portes.recharger()
        zones.recharger()
    }

    function apresZone() {
        setModaleZone(null)
        toutRecharger()
    }

    function apresPorte() {
        setModalePorte(null)
        portes.recharger()
    }

    function apresSuppressionZone() {
        setIdZone(null)
        apresZone()
    }

    const erreur = portes.erreur ?? zones.erreur
    const pret = portes.donnees !== null && zones.donnees !== null

    return (
        <>
            <PageHeader titre="Zones et portes"
                        actions={
                            <Button icone={Plus} disabled={!pret} onClick={() => setModalePorte({ porte: null })}>Nouvelle porte</Button>
                        }
            />
            {erreur && <ErrorState message={erreur} onReessayer={toutRecharger} />}
            {!erreur && !pret && <LoadingState />}
            {!erreur && pret && (
                <div className={styles.contenu}>
                    <section className={styles.zones}>
                        <div className={styles.entete}>
                            <h2 className={styles.titre}>Zones</h2>
                            <div className={styles.boutons}>
                                {zoneChoisie && (
                                    <Button variante="secondaire" onClick={() => setModaleZone({ zone: zoneChoisie })}>Modifier</Button>
                                )}
                                <Button variante="secondaire" icone={Plus} onClick={() => setModaleZone({ zone: null })}>Nouvelle</Button>
                            </div>
                        </div>
                        <Table colonnes={colonnesZones} lignes={zones.donnees ?? []} cleLigne={(z) => z.id}
                               onClicLigne={choisirZone} ligneSelectionnee={idZone} messageVide="Aucune zone"
                        />
                    </section>
                    <section className={styles.portes}>
                        <div className={styles.entete}>
                            <h2 className={styles.titre}>Portes</h2>
                        </div>
                        <Table colonnes={COLONNES_PORTES} lignes={portesVisibles} cleLigne={(p) => p.id}
                               onClicLigne={(p) => setModalePorte({ porte: p })} messageVide="Aucune porte dans cette zone"
                        />
                    </section>
                </div>
            )}
            {modaleZone && (
                <ZoneModal zone={modaleZone.zone} nbPortes={listePortes.filter((p) => p.zoneId === modaleZone.zone?.id).length} onFermer={() => setModaleZone(null)} onEnregistrer={apresZone} onSupprimer={apresSuppressionZone}/>
            )}
            {modalePorte && (
                <PorteModal porte={modalePorte.porte} zones={zones.donnees ?? []} zoneParDefaut={idZone} onFermer={() => setModalePorte(null)} onEnregistrer={apresPorte}/>
            )}
        </>
    )
}