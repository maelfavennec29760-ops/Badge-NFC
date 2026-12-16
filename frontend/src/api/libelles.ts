import type { MotifBlocage, MotifRefus } from "./types";

export const MOTIFS: Record<MotifBlocage, string> = {
    "PERDU": "Badge perdu",
    "VOLE": "Badge volé",
    "DEPART": "Départ du salarié",
    "AUTRE": "Autre"
}

export const MOTIFS_REFUS: Record<MotifRefus, string> = {
    "BADGE_INCONNU": "Badge inconnu",
    "BADGE_BLOQUE": "Badge bloqué",
    "SIGNATURE_INVALIDE": "Signature invalide",
    "UTILISATEUR_INACTIF": "Salarié inactif",
    "ACCES_NON_AUTORISE": "Accès non autorisé",
    "FERMETURE_DIMANCHE": "Usine fermée le dimanche",
    "CARTE_NON_CORRESPONDANTE": "Carte non correspondante"
}