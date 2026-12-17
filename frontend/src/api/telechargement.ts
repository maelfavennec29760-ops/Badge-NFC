import { appelApiFichier } from "./client";

// Récupère le fichier avec le token, puis le fait enregistrer par le navigateur
export async function telechargerFichier(chemin: string, nomFichier: string): Promise<void> {
    const fichier = await appelApiFichier(chemin)
    const adresse = URL.createObjectURL(fichier)
    const lien = document.createElement("a")
    lien.href = adresse
    lien.download = nomFichier
    lien.click()
    URL.revokeObjectURL(adresse)
}