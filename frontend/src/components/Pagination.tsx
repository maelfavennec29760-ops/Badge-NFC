import Button from './Button'
import styles from '../styles/Pagination.module.scss'

type Props = {
    page: number // Commence à 0, comme dans le back
    totalPages: number
    onChanger: (page: number) => void
}

export default function Pagination({ page, totalPages, onChanger }: Props) {
    // Une seule page, ou aucune : rien à afficher
    if(totalPages <= 1) return null

    return (
        <nav className={styles.pagination} aria-label="Pagination">
            <Button variante="secondaire" disabled={page === 0} onClick={() => onChanger(page - 1)}>Précédent</Button>
            <span>Page {page + 1} sur {totalPages}</span>
            <Button variante="secondaire" disabled={page >= totalPages - 1} onClick={() => onChanger(page + 1)}>Suivant</Button>
        </nav>
    )
}