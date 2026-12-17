// "PT7H30M" -> 450, "PT-1H-30M" -> -90
export function enMinutes(iso: string): number {
    const morceaux = iso.match(/^PT(?:(-?\d+)H)?(?:(-?\d+)M)?(?:-?[\d.]+S)?$/)
    if (!morceaux) return 0
    return Number(morceaux[1] ?? 0) * 60 + Number(morceaux[2] ?? 0)
}

// "PT7H5M" -> "7 h 05"
export function formaterDuree(iso: string): string {
    const total = enMinutes(iso)
    const signe = total < 0 ? "-" : ""
    const absolu = Math.abs(total)
    const heures = Math.floor(absolu / 60)
    const minutes = absolu % 60
    return `${signe}${heures} h ${String(minutes).padStart(2, "0")}`
}