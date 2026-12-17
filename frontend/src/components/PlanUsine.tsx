import type { Leds } from '../api/useLeds'
import styles from '../styles/PlanUsine.module.scss'

const ZONES = [
    { nom: "Bureaux", x: 20, y: 20, largeur: 250, hauteur: 180 },
    { nom: "Laboratoire", x: 270, y: 20, largeur: 250, hauteur: 180 },
    { nom: "Salle serveurs", x: 520, y: 20, largeur: 260, hauteur: 180 },
    { nom: "Accueil", x: 20, y: 200, largeur: 210, hauteur: 200 },
    { nom: "Atelier de production", x: 230, y: 200, largeur: 310, hauteur: 200 },
    { nom: "Entrepôt", x: 540, y: 200, largeur: 240, hauteur: 200 }
]

// x et y : le centre de la porte. verticale : la porte est dans un mur vertical
const PORTES = [
    { numero: 1, nom: "Entrée principale", x: 20, y: 300, verticale: true },
    { numero: 2, nom: "Accueil - Atelier", x: 230, y: 300, verticale: true },
    { numero: 3, nom: "Accueil - Bureaux", x: 125, y: 200, verticale: false },
    { numero: 4, nom: "Bureaux - Laboratoire", x: 270, y: 110, verticale: true },
    { numero: 5, nom: "Laboratoire - Atelier", x: 395, y: 200, verticale: false },
    { numero: 6, nom: "Salle serveurs", x: 520, y: 110, verticale: true },
    { numero: 7, nom: "Atelier - Entrepôt", x: 540, y: 300, verticale: true },
    { numero: 8, nom: "Quai de livraison", x: 780, y: 300, verticale: true },
    { numero: 9, nom: "Sortie atelier", x: 385, y: 400, verticale: false },
    { numero: 10, nom: "Entrée du personnel", x: 145, y: 20, verticale: false }
]

export default function PlanUsine({ leds }: { leds: Leds }) {
    return (
        <svg viewBox="0 0 800 420" className={styles.plan} role="img" aria-label="Plan de l'usine">
            {ZONES.map((z) => (
                <g key={z.nom}>
                    <rect x={z.x} y={z.y} width={z.largeur} height={z.hauteur} className={styles.zone} />
                    <text x={z.x + z.largeur / 2} y={z.y + z.hauteur / 2} className={styles.nomZone}>{z.nom}</text>
                </g>
            ))}
            {PORTES.map((p) => {
                 const svgId = `porte-${p.numero}`
                 const led = leds[svgId]
                 const largeur = p.verticale ? 8 : 48
                 const hauteur = p.verticale ? 48 : 8
                 const couleur = led === "AUTORISE" ? styles.autorise : led === "REFUSE" ? styles.refuse : ""
                 return (
                    <g key={svgId} id={svgId}>
                        <title>{p.nom}</title>
                        <rect x={p.x - largeur / 2} y={p.y - hauteur / 2} width={largeur} height={hauteur} className={styles.ouverture}/>
                        <circle cx={p.x} cy={p.y} r={12} className={`${styles.led} ${couleur}`} />
                        <text x={p.x} y={p.y} className={styles.numero}>{p.numero}</text>
                    </g>
                 )
            })}
        </svg>
    )
}