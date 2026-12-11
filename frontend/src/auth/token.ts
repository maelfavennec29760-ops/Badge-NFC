const CLE = 'badge-nfc.token'

export function lireToken(): string | null {
    return sessionStorage.getItem(CLE)
}

export function enregistrerToken(token: string): void {
    sessionStorage.setItem(CLE, token)
}

export function effacerToken(): void {
    sessionStorage.removeItem(CLE)
}