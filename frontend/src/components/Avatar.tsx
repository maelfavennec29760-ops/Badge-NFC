import { usePhoto } from '../api/usePhoto'
import styles from '../styles/Avatar.module.scss'

type Props = {
    nom: string 
    photoUrl: string | null
}

// "Jean Aimarre" -> "JA"
function initiales(nom: string): string {
    return nom.split(" ").map((mot) => mot.charAt(0)).slice(0, 2).join("")
}

// Petite photo ronde, ou les initiales s'il n'y à pas de photo
export default function Avatar({ nom, photoUrl }: Props) {
    const adresse = usePhoto(photoUrl)

    return adresse ? (
        <img className={styles.avatar} src={adresse} alt={`Photo de ${nom}`} />
    ) : (
        <div className={styles.avatar} aria-hidden="true">{initiales(nom)}</div>
    )
}