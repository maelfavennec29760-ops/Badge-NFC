import { useApi } from '../api/useApi'
import type { Badge, Utilisateur } from '../api/types'
import { ErrorState, LoadingState } from './States'
import { useState } from 'react'
import { useNavigate } from 'react-router'
import { Ban, LockOpen, CreditCard, Pencil } from 'lucide-react'
import { debloquerBadge } from '../api/badges'
import { MOTIFS } from '../api/libelles'
import styles from '../styles/FicheUtilisateur.module.scss'
import PhotoUtilisateur from './PhotoUtilisateur'
import BloquerBadgeModal from './BloquerBadgeModal'
import Button from './Button'
import StatusBadge from './StatusBadge'
import PortesException from './PortesException'
import UtilisateurModal from './UtilisateurModal'

type Props = {
    utilisateur: Utilisateur
    onModifie: () => void // Prévient la page que les données ont changé
}

// "2026-12-03T10:37:06Z" → "03/12/2026"
function formaterDate(iso: string): string {
    return new Date(iso).toLocaleDateString("fr-FR")
}

export default function FicheUtilisateur({ utilisateur, onModifie }: Props) {
    const { donnees: badges, erreur, recharger } = useApi<Badge[]>(`/api/badges?utilisateurId=${utilisateur.id}`)
    const badgeActif = badges?.find((b) => b.statut === "ACTIF")
    const dernierBadge: Badge | undefined = [...(badges ?? [])].sort((a, b) => b.encodeLe.localeCompare(a.encodeLe))[0]
    const badge = badgeActif ?? dernierBadge
    const [envoi, setEnvoi] = useState(false)
    const [erreurAction, setErreurAction] = useState<string | null>(null)
    const [modaleOuverte, setModaleOuverte] = useState(false)
    const [edition, setEdition] = useState(false)
    const navigate = useNavigate()
    const peutEncoder = utilisateur.actif && badges !== null && !badgeActif

    function apresBlocage() {
        setModaleOuverte(false)
        recharger()
        onModifie()
    }

    function apresModification() {
        setEdition(false)
        onModifie()
    }

    async function debloquer(id: number) {
        setEnvoi(true)
        setErreurAction(null)
        try {
            await debloquerBadge(id)
            recharger()
            onModifie()
        } catch (e) {
            setErreurAction(e instanceof Error ? e.message : "Erreur lors du déblocage")
        } finally {
            setEnvoi(false)
        }
    }

    return (
        
        <section className={styles.fiche} aria-label="Fiche du salarié">
            <div className={styles.identite}>
                <PhotoUtilisateur key={utilisateur.id} utilisateur={utilisateur} onModifie={onModifie}/>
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
                    <div><dt>Carte</dt><dd>{badge?.uidCarte ?? "-"}</dd></div>
                    <div><dt>Encodé le</dt><dd>{badge ? formaterDate(badge.encodeLe) : "-"}</dd></div>
                    {badge?.statut === "BLOQUE" && (
                        <>
                            <div><dt>Badge</dt><dd><StatusBadge statut="bloque"/></dd></div>
                            <div>
                                <dt>Motif</dt>
                                <dd>
                                    {badge.motifBlocage ? MOTIFS[badge.motifBlocage] : "-"}
                                    {badge.bloqueLe && `(${formaterDate(badge.bloqueLe)})`}
                                </dd>
                            </div>
                        </>
                    )}
                </dl>
            )}
            <PortesException utilisateur={utilisateur} onModifie={onModifie}/>
            {badgeActif && (
                <div className={styles.actions}>
                    <Button variante="danger" icone={Ban} onClick={() => setModaleOuverte(true)}>
                        Bloquer le badge
                    </Button>
                </div>
            )}
            {modaleOuverte && badgeActif && (
                <BloquerBadgeModal badge={badgeActif} onFermer={() => setModaleOuverte(false)} onBloque={apresBlocage}/>
            )}
            {badge?.statut === "BLOQUE" && (
                <div className={styles.actions}>
                    <Button variante="secondaire" icone={LockOpen} disabled={envoi} onClick={() => debloquer(badge.id)}>
                        {envoi ? "Déblocage..." : "Débloquer le badge"}
                    </Button>
                </div>
            )}
            {peutEncoder && (
                <div className={styles.actions}>
                    <Button icone={CreditCard} onClick={() => navigate(`/encodage?utilisateurId=${utilisateur.id}`)}>
                        Encoder un badge
                    </Button>
                </div>
            )}
            <div className={styles.actions}>
                <Button variante="secondaire" icone={Pencil} onClick={() => setEdition(true)}>Modifier</Button>
            </div>
            {edition && (
                <UtilisateurModal utilisateur={utilisateur} onFermer={() => setEdition(false)} onEnregistrer={apresModification}/>
            )}
            {erreurAction && <p className={styles.erreur} role="alert">{erreurAction}</p>}
        </section>
    )
}