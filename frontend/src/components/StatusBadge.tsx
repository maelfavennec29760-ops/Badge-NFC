import styles from '../styles/StatusBadge.module.scss'

export type Statut = "autorise" | "refuse" | "actif" | "bloque" | "en-ligne" | "hors-ligne" | "non-encode" | "oubli" | "en-cours"

type ConfigStatut = {
    libelle: string
    couleur: "vert" | "rouge" | "orange" | "neutre"
}

// Pour chaque statut : le texte affiché et la couleur
const CONFIG: Record<Statut, ConfigStatut> = {
    "autorise": { libelle: "Autorisé", couleur: "vert" },
    "refuse": { libelle: "Refusé", couleur: "rouge" },
    "actif": { libelle: "Actif", couleur: "vert" },
    "bloque": { libelle: "Bloqué", couleur: "rouge" },
    "en-ligne": { libelle: "En-ligne", couleur: "vert" },
    "hors-ligne": { libelle: "Hors-ligne", couleur: "orange" },
    "non-encode": { libelle: "Non encodé", couleur: "neutre" },
    "oubli" : { libelle: "Oubli", couleur: "orange" },
    "en-cours": { libelle: "En cour", couleur: "neutre" }
}

export default function StatusBadge({ statut }: { statut: Statut }) {
    const { libelle, couleur } = CONFIG[statut]
    return <span className={`${styles.badge} ${styles[couleur]}`}>{libelle}</span>
}