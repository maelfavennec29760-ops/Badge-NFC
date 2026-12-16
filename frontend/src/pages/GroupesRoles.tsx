import { useState } from 'react'
import type { Groupe, Role } from '../api/types'
import { useApi } from '../api/useApi'
import { ErrorState, LoadingState } from '../components/States'
import { Plus } from 'lucide-react'
import PageHeader from '../components/PageHeader'
import Table, { type Colonne } from '../components/Table'
import Button from '../components/Button'
import RoleModal from '../components/RoleModal'
import styles from '../styles/GroupesRoles.module.scss'

const COLONNES_ROLES: Colonne<Role>[] = [
    {cle: "nomRole",titre: "Rôle", rendu: (r) => r.nom},
    {cle: "NomGroue", titre: "Groupe", rendu: (g) => g.groupeNom},
    {cle: "AccesDimanche", titre: "Accès Dimanche", rendu: (r) => r.accesDimanche ? "Oui" : "Non"}
]

export default function GroupesRoles() {
    // Deux appels : on garde chaque résultat entier, pour ne pas mélanger les noms
    const groupes = useApi<Groupe[]>('/api/groupes')
    const roles = useApi<Role[]>('/api/roles')
    const [idGroupe, setIdGroupe] = useState<number | null>(null) // null = tous les rôles
    const [modale, setModale] = useState<{ role: Role | null } | null>(null) // null = fermé, { role: null } = création, { role } = modification

    const listeRoles = roles.donnees ?? []

    const colonnesGroupes: Colonne<Groupe>[] = [
        {cle: "nom", titre: "Groupe", rendu: (g) => g.nom},
        {cle: "roles", titre: "Rôles", largeur: "90px", rendu: (g) => listeRoles.filter((r) => r.groupeId === g.id).length}
    ]

    const rolesVisible: Role[] = idGroupe === null
        ? listeRoles
        : listeRoles.filter((role) => role.groupeId === idGroupe)

    function choisirGroupe(groupe: Groupe) {
        setIdGroupe((prevId) => (prevId === groupe.id ? null : groupe.id))
    }

    function toutRecharger() {
        groupes.recharger()
        roles.recharger()
    }

    function apresEnregistrement() {
        setModale(null)
        roles.recharger()
    }

    const erreur = groupes.erreur ?? roles.erreur
    const pret = groupes.donnees !== null && roles.donnees !== null

    return (
        <>
            <PageHeader titre="Groupes et rôles"
                        actions={
                            <Button icone={Plus} disabled={!pret} onClick={() => setModale({ role:null })}>Nouveau rôle</Button>
                        }
            />
            {erreur && <ErrorState message={erreur} onReessayer={toutRecharger} />}
            {!erreur && !pret && <LoadingState />}
            {!erreur && pret && (
                <div className={styles.contenu}>
                    <section className={styles.groupes}>
                        <h2 className={styles.titre}>Groupes</h2>
                        <Table colonnes={colonnesGroupes} lignes={groupes.donnees ?? []}
                               cleLigne={(g) => g.id} onClicLigne={choisirGroupe}
                               ligneSelectionnee={idGroupe} messageVide="Aucun groupe"
                        />
                    </section>
                    <section className={styles.roles}>
                        <h2 className={styles.titre}>Rôles</h2>
                        <Table colonnes={COLONNES_ROLES} lignes={rolesVisible} cleLigne={(r) => r.id} onClicLigne={(r) => setModale({ role: r })} messageVide="Aucun rôle dans ce groupe"/>
                    </section>
                </div>
            )}
            {modale && (
                <RoleModal role={modale.role} groupes={groupes.donnees ?? []} groupeParDefaut={idGroupe} onFermer={() => setModale(null)} onEnregistrer={apresEnregistrement}/>
            )}
        </>
    )
}