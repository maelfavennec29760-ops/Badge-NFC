// "2026-12-07T08:12:00Z" -> "09:12"
export function formaterHeure(iso: string): string {
    return new Date(iso).toLocaleTimeString("fr-FR", { hour: "2-digit", minute: "2-digit" })
}

// "2026-12-16T09:19:10Z" -> "16/12/2026 10:19:10", à l'heure de l'ordinateur
export function formaterDateHeure(iso: string): string {
    return new Date(iso).toLocaleString("fr-FR", { dateStyle: "short", timeStyle: "medium" })
}