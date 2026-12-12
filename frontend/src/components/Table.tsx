import type { KeyboardEvent, ReactNode } from 'react'
import { EmptyState } from './States'
import styles from '../styles/Table.module.scss'

// Une colonne : son titre, et comment afficher la cellule d'une ligne
export type Colonne<T> = {
    cle: string                    // Identifiant unique de la colonne (sert de key React)
    titre: string                  // Texte de l'en-tête
    rendu: (ligne: T) => ReactNode // Ce qu'on affiche dans la cellule pour cette ligne
    largeur?: string               // Optionnel, ex : 120px
}

type Props<T> = {
    colonnes: Colonne<T>[]
    lignes: T[]
    cleLigne: (ligne: T) => string | number    // Comment identifier une ligne (son id)
    onClicLigne?: (ligne: T) => void          // Si fourni, les lignes deviennent cliquables
    ligneSelectionnee?: string | number | null // Id de la ligne à surligner
    messageVide?: string
}

export default function Table<T>({
    colonnes,
    lignes,
    cleLigne,
    onClicLigne,
    ligneSelectionnee,
    messageVide = "Aucune données à afficher"
}: Props<T>) {
    // Liste vide : on affiche l'état vide au lieu d'un tableau sans lignes
    if(lignes.length === 0) {
        return <EmptyState message={messageVide}/>
    }

    const cliquable = onClicLigne !== undefined

    // Entrée ou Espace sur une ligne = clic (accessibilité clavier)
    function auClavier(evenement: KeyboardEvent<HTMLTableRowElement>, ligne: T) {
        if(evenement.key === "Enter" || evenement.key === " ") {
            evenement.preventDefault()
            onClicLigne?.(ligne)
        }
    }

    return (
        <div className={styles.conteneur}>
            <table className={styles.table}>
                <thead>
                    <tr>
                        {colonnes.map((colonne) => (<th key={colonne.cle} style={{ width: colonne.largeur }}>{colonne.titre}</th>))}
                    </tr>
                </thead>
                <tbody>
                    {lignes.map((ligne) => {
                        const cle = cleLigne(ligne)
                        const selectionnee = cle === ligneSelectionnee
                        const classes = [
                            cliquable && styles.cliquable,
                            selectionnee && styles.selectionnee,
                        ].filter(Boolean).join(" ")
                        return (
                            <tr key={cle} className={classes} onClick={cliquable ? () => onClicLigne?.(ligne) : undefined}
                                onKeyDown={cliquable ? (e) => auClavier(e, ligne) : undefined}
                                tabIndex={cliquable ? 0 : undefined} aria-selected={cliquable ? selectionnee : undefined}
                            >
                                {colonnes.map((colonne) => (<td key={colonne.cle}>{colonne.rendu(ligne)}</td>))}
                            </tr>
                        )
                    })}
                </tbody>
            </table>
        </div>
    )
}