import type { ReactNode } from 'react'
import styles from '../styles/PageHeader.module.scss'

type Props = {
    titre: string
    sousTitre?: string
    actions?: ReactNode // Boutons, champs de recherche...
}

export default function PageHeader({ titre, sousTitre, actions }: Props) {
    return (
        <header className={styles.header}>
            <div>
                <h1 className={styles.titre}>{titre}</h1>
                {sousTitre && <p className={styles.sousTitre}>{sousTitre}</p>}
            </div>
            {actions && <div className={styles.actions}>{actions}</div>}
        </header>
    )
}