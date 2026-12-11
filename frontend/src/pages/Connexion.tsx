import { useState, type SubmitEvent } from 'react'
import { useNavigate } from 'react-router'
import { useLocation } from 'react-router'
import { connexion } from '../api/auth'
import { enregistrerToken } from '../auth/token'
import { Lock } from 'lucide-react'
import styles from '../styles/Connexion.module.scss'

export default function Connexion() {

    const [identifiant, setIdentifiant] = useState('')
    const [motDePasse, setMotDePasse] = useState('')
    const [erreur, setErreur] = useState<string | null>(null)
    const [enCours, setEnCours] = useState(false)
    const navigate = useNavigate()
    const location = useLocation()
    const etat = location.state as { depuis?: string; message?: string } | null
    const destination = etat?.depuis ?? '/'

    async function envoyer(evenement: SubmitEvent<HTMLFormElement>) {
        evenement.preventDefault()
        setErreur(null)
        setEnCours(true)
        try {
            const token = await connexion(identifiant, motDePasse)
            enregistrerToken(token)
            navigate(destination, { replace: true })
        } catch (error) {
            setErreur(error instanceof Error ? error.message : "Erreur inatendu")
        } finally {
            setEnCours(false)
        }
    }
    
    return (
        <main className={styles.page}>
            <div className={styles.carte}>
                <div className={styles.icone}>
                    <Lock size={26}/>
                </div>
                <h1 className={styles.titre}>Badge NFC</h1>
                <p className={styles.sousTitre}>Connexion administrateur</p>
                {etat?.message && <p className={styles.info}>{etat.message}</p>}
                <form className={styles.formulaire} onSubmit={envoyer}>
                    <label className={styles.champ}>
                        Identifiant
                        <input value={identifiant} onChange={(e) => setIdentifiant(e.target.value)} autoComplete="username" required/>
                    </label>
                    <label className={styles.champ}>
                        Mot de passe 
                        <input type="password" value={motDePasse} onChange={(e) => setMotDePasse(e.target.value)} autoComplete="current-password" required/>
                    </label>
                    {erreur && <p className={styles.erreur} role="alert">{erreur}</p>}
                    <button className={styles.bouton} type="submit" disabled={enCours}>
                        {enCours ? "Connexion" : "Se connecter"}
                    </button>
                </form>
            </div>    
        </main>
    )
} 