import { useState } from 'react'
import { useSearchParams } from 'react-router'
import { CircleCheck, CreditCard, RotateCw } from 'lucide-react'
import { useApi } from '../api/useApi'
import { demanderEncodage } from '../api/badges'
import type { EvenementEncodage, Passerelle, Utilisateur } from '../api/types'
import PageHeader from '../components/PageHeader'
import Button from '../components/Button'
import { ErrorState, LoadingState } from '../components/States'
import styles from '../styles/Encodage.module.scss'
import { useFlux } from '../api/useFlux'

// Les 4 moments de la page
type Etape = "choix" | "envoi" | "attente" | "termine"

export default function Encodage() {
    const [parametres] = useSearchParams()
    const utilisateurs = useApi<Utilisateur[]>('/api/utilisateurs')
    const passerelles = useApi<Passerelle[]>('/api/passerelles/connectees')

    const [utilisateurId, setUtilisateurId] = useState(parametres.get("utilisateurId") ?? "")
    const [passerelleId, setPasserelleId] = useState("")
    const [badgeUuid, setBadgeUuid] = useState<string | null>(null)
    const [etape, setEtape] = useState<Etape>("choix")
    const [resultat, setResultat] = useState<EvenementEncodage | null>(null)
    const [erreur, setErreur] = useState<string | null>(null)

    useFlux({
        encodage: (evenement) => {
            if(evenement.badgeUuid !== badgeUuid) return
            setResultat(evenement)
            setEtape("termine")
        }
    })

    // On ne propose que les salariés sans badge actif
    const sansBadge = utilisateurs.donnees?.filter(u => u.statutBadge !== "ACTIF") ?? []

    // La passerelle choisie, pour l'afficher pendant l'attente
    const passerelleChoisie = passerelles.donnees?.find((p) => p.id === Number(passerelleId))

    async function transferer() {
        setEtape("envoi")
        setErreur(null)
        try {
            const reponse = await demanderEncodage(Number(utilisateurId), Number(passerelleId))
            setBadgeUuid(reponse.badgeUuid)
            setEtape("attente")
        } catch (e) {
            setErreur(e instanceof Error ? e.message : "Erreur inattendue")
            setEtape("choix")
        }
    }

    function nouvelEncodage() {
        setEtape("choix")
        setResultat(null)
        setBadgeUuid(null)
        setErreur(null)
        setUtilisateurId("")
        utilisateurs.recharger()
    }

    if(utilisateurs.chargement || passerelles.chargement) return <LoadingState />
    if(utilisateurs.erreur) return <ErrorState message={utilisateurs.erreur} onReessayer={utilisateurs.recharger}/>

    return (
        <>
            <PageHeader titre="Encoder un badge" sousTitre="La passerelle écrira le badge sur une carte vierge" />
            <section className={styles.carte}>
                <label className={styles.champ}>
                    Salarié
                    <select value={utilisateurId} onChange={(e) => setUtilisateurId(e.target.value)} disabled={etape !== "choix"}>
                        <option value="">Choisir un salarié</option>
                        {sansBadge.map((u) => (
                            <option key={u.id} value={u.id}>{u.prenom} {u.nom} ({u.matricule})</option>
                        ))}
                    </select>
                </label>
                <label className={styles.champ}>
                    Passerelle
                    <select value={passerelleId} onChange={(e) => setPasserelleId(e.target.value)} disabled={etape !== "choix"}>
                        <option value="">Choisir une passerelle</option>
                        {passerelles.donnees?.map((p) => (
                            <option key={p.id} value={p.id}>{p.nom}</option>
                        ))}
                    </select>
                </label>
                {passerelles.donnees?.length === 0 && (
                    <p className={styles.aide}>
                        Aucune passerelle connectée.{" "}
                        <Button variante="secondaire" icone={RotateCw} onClick={passerelles.recharger}>Actualiser</Button>
                    </p>
                )}
                {erreur && <p className={styles.erreur} role="alert">{erreur}</p>}
                {etape === "termine" && resultat ? (
                    <div className={styles.resultat}>
                        {resultat.reussi ? (
                            <p className={styles.reussi} role="status">
                                <CircleCheck size={20} aria-hidden="true"/>
                                Badge encodé pour {resultat.salarie}
                            </p>
                        ) : (
                            <p className={styles.erreur} role="alert">
                                Encodage échoué : {resultat.raison}
                            </p>
                        )}
                        <Button icone={RotateCw} onClick={nouvelEncodage}>Nouvel encodage</Button>
                    </div>
                ) : etape === "attente" ? (
                    <div className={styles.resultat}>
                        <p className={styles.attente} role="status">
                            En attente de la carte sur {passerelleChoisie?.nom ?? "la passerelle"}...
                            <span className={styles.uuid}>Demande {badgeUuid}</span>
                        </p>
                        <Button variante="secondaire" onClick={nouvelEncodage}>Annuler</Button>
                    </div>
                    ) : (
                        <Button icone={CreditCard} onClick={transferer} disabled={etape !== "choix" || !utilisateurId || !passerelleId}>
                            {etape === "envoi" ? "Transfert..." : "Transférer vers la passerelle"}
                        </Button>
                    )}
            </section>
        </>
    )
}