type LoginResponse = { token: string }

// Renvoie le token, ou lève une erreure avec un message prêt à afficher
export async function connexion(identifiant: string, motDePasse: string): Promise<string> {
    let reponse: Response
    try {
        reponse = await fetch('/api/auth/login', {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ identifiant, motDePasse })
        })
    } catch {
        // Fetch n'échoue que si le serveur ne répond pas du tout (réseau, serveur éteint)
        throw new Error("Serveur injoignable")
    }
    if(reponse.status === 401) {
        throw new Error("Identifiant ou mot de passe incorrect")
    }
    if(!reponse.ok) {
        throw new Error(`Erreur du serveur (${reponse.status})`)
    }
    const donnees: LoginResponse = await reponse.json()
    return donnees.token
}