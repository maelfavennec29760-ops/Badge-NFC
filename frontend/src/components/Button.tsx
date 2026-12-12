import type { ComponentProps } from 'react'
import type { LucideIcon } from 'lucide-react'
import styles from '../styles/Button.module.scss'

type ButtonVariant = "primaire" | "secondaire" | "danger"

// Toutes les props d'un <button> natif (onClick, disabled, type...) + les nôtres
type Props =  ComponentProps<"button"> & {
    variante?: ButtonVariant
    icone?: LucideIcon
}

export default function Button({ variante = "primaire", icone: Icone, type = "button", className, children, ...reste}: Props) {
    // Classe de base + classe de la variante + classe éventuelle passée par le parent
    const classes = [styles.button, styles[variante], className].filter(Boolean).join(' ')
    return (
        <button type={type} className={classes} {...reste}>
            {Icone && <Icone size={16} aria-hidden="true"/>}
            {children}
        </button>
    )
}