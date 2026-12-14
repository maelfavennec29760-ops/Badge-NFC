import { useEffect, useId, type ReactNode } from 'react'
import { X } from 'lucide-react'
import styles from '../styles/Modal.module.scss'

type Props = {
    ouverte: boolean
    titre: string
    onFermer: () => void 
    children: ReactNode
    actions?: ReactNode // Les boutons du bas (Annuler, enregistrer...)
}

export default function Modal({ ouverte, titre, onFermer, children, actions }: Props) {
    const idTitre = useId() // Id unique pour relier le titre à la modal (accessibilité)

    // Fermer la modal avec la touche échape
    useEffect(() => {
        if(!ouverte) return
        function surTouche(e: KeyboardEvent) {
            if(e.key === "Escape") {
                onFermer()
            }
        }
        document.addEventListener("keydown", surTouche)
        return () => {
            document.removeEventListener("keydown", surTouche)
        }
    }, [ouverte, onFermer])

    if(!ouverte) {
        return null
    }

    return (
        <div className={styles.fond} onClick={onFermer}>
            <div className={styles.modale} role="dialog" aria-modal="true"
                 aria-labelledby={idTitre} onClick={(e) => e.stopPropagation()}>
                    <header className={styles.entete}>
                        <h2 id={idTitre}>{titre}</h2>
                        <button type="button" className={styles.fermer} onClick={onFermer} aria-label="fermer">
                            <X size={18} aria-hidden="true"/>
                        </button>
                    </header>
                    <div className={styles.corps}>{children}</div>
                    {actions && <footer className={styles.pied}>{actions}</footer>}
            </div>
        </div>
    )
}