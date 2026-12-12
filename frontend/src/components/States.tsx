import { LoaderCircle, Inbox, TriangleAlert, RotateCw } from 'lucide-react'
import Button from './Button'
import styles from '../styles/States.module.scss'

export function LoadingState() {
    return (
        <div className={styles.etat} role="status">
            <LoaderCircle size={28} className={styles.tourne} aria-hidden="true" />
            <p>Chargement...</p>
        </div>
    )
}

export function EmptyState({ message }: { message: string }) {
    return (
        <div className={styles.etat}>
            <Inbox size={28} aria-hidden="true" />
            <p>{message}</p>
        </div>
    )
}

type ErrorStateProps = {
    message: string
    onReessayer?: () => void
}

export function ErrorState({ message, onReessayer }: ErrorStateProps) {
    return (
        <div className={`${styles.etat} ${styles.erreur}`} role="alert">
            <TriangleAlert size={28} aria-hidden="true" />
            <p>{message}</p>
            {onReessayer && (
                <Button variante="secondaire" icone={RotateCw} onClick={onReessayer}>
                    Réessayer
                </Button>
            )}
        </div>
    )
}