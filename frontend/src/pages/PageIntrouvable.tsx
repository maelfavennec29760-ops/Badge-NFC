import { useApi } from "../api/useApi"

type Moi = { identifiant: string }

export default function PageIntrouvable() {
    const { donnees, erreur, chargement } = useApi<Moi>('/api/auth/moi')
    return (
        <>
            <h1>Tableau de bord</h1>
            {chargement && <p>Chargement...</p>}
            {erreur && <p role="alert">{erreur}</p>}
            {donnees && <p>Connecté en tant que <strong>{donnees.identifiant}</strong></p>}
        </>
    )
}