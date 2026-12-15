import { useState } from 'react'
import { useApi } from '../api/useApi'
import type { StatutBadge,Utilisateur } from '../api/types'
import StatusBadge, { type Statut } from '../components/StatusBadge'
import PageHeader from '../components/PageHeader'
import { ErrorState, LoadingState } from '../components/States'
import Table, { type Colonne } from '../components/Table'
import styles from '../styles/Utilisateurs.module.scss'
import FicheUtilisateur from '../components/FicheUtilisateur'
import Button from '../components/Button'
import { Plus } from 'lucide-react'
import UtilisateurModal from '../components/UtilisateurModal'

const COLONNES: Colonne<Utilisateur>[] = [
    {cle: "nom", titre: "Nom", rendu: (u) => `${u.nom} ${u.prenom}`},
    {cle: "matricule", titre: "Matricule", rendu: (u) => u.matricule},
    {cle: "role", titre: "Rôle", rendu: (u) => u.roleNom},
    {cle: "service", titre: "Service", rendu: (u) => u.service ?? "-"},
    {cle: "badge", titre: "Badge", rendu: (u) => <StatusBadge statut={versStatut(u.statutBadge)} />}
]

// Traduit le statut du back vers celui du composant
function versStatut(statut: StatutBadge | null): Statut {
    switch (statut) {
        case "ACTIF":
            return "actif"
        case "BLOQUE":
            return "bloque"
        case null:
            return "non-encode"
    }
}

export default function Utilisateurs() {
    const { donnees, erreur, recharger } = useApi<Utilisateur[]>('/api/utilisateurs')
    const [recherche, setRecherche] = useState("")
    const [idSelectionne, setIdSelectionne] = useState<number | null>(null)
    const [creation, setCreation] = useState(false)
    const texte = recherche.trim().toLowerCase()
    const visibles: Utilisateur[] = (donnees ?? []).filter((u) => 
    `${u.nom} ${u.prenom} ${u.matricule}`.toLowerCase().includes(texte))
    const selectionne = donnees?.find((u) => u.id === idSelectionne) ?? null

    function apresCreation(nouveau: Utilisateur) {
        setCreation(false)
        setRecherche("")
        setIdSelectionne(nouveau.id)
        recharger()
    }

    return (
        <>
            <PageHeader titre="Utilisateurs"
                actions={
                    <>
                        <input type="search" className={styles.recherche}
                           placeholder="Nom, matricule..." aria-label="Rechercher un utilisateur"
                           value={recherche} onChange={(e) => setRecherche(e.target.value)} />
                        <Button icone={Plus} onClick={() => setCreation(true)}>Nouveau salarié</Button>
                    </>
                }
            />
            {erreur && <ErrorState message={erreur} onReessayer={recharger} />}
            {!erreur && !donnees && <LoadingState />}
            {donnees && (
                <div className={styles.contenu}>
                    <div className={styles.liste}>
                        <Table colonnes={COLONNES} lignes={visibles} cleLigne={(u) => u.id} onClicLigne={(u) => setIdSelectionne(u.id)} ligneSelectionnee={idSelectionne} messageVide="Aucun utilisateur trouvé"/>
                    </div>
                    {selectionne && (
                        <div className={styles.panneau}>
                            <FicheUtilisateur key={selectionne.id} utilisateur={selectionne} onModifie={recharger}/>
                        </div>
                    )}
                </div>
            )}
            {creation && (
                <UtilisateurModal utilisateur={null} onFermer={() => setCreation(false)} onEnregistrer={apresCreation}/>
            )}
        </>
    )
}