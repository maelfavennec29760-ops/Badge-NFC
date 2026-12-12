import { NavLink, Outlet, useNavigate } from "react-router"
import { effacerToken } from "../auth/token"
import type { LucideIcon } from "lucide-react"
import { LayoutDashboard, Users, CreditCard, Shield, DoorOpen, ScrollText, Clock, IdCard, LogOut } from 'lucide-react'
import styles from '../styles/Layout.module.scss'

// Un lien du menu : son chemin, son libellé et son icone
type LienMenu = { chemin: string, libelle: string, icone: LucideIcon }

const LIENS: LienMenu[] = [
    { chemin: '/', libelle: "Tableau de bord", icone: LayoutDashboard },
    { chemin: '/utilisateurs', libelle: "Utilisateurs", icone: Users },
    { chemin: '/encodage', libelle: "Encoder un badge", icone: CreditCard },
    { chemin: '/groupes', libelle: "Groupes et rôles", icone: Shield },
    { chemin: '/zones', libelle: "Zones et portes", icone: DoorOpen },
    { chemin: '/journal', libelle: "Journal des accès", icone: ScrollText },
    { chemin: '/pointages', libelle: "Pointages", icone: Clock }
]

export default function Layout() {
    const navigate = useNavigate()

    function seDeconnecter() {
        effacerToken()
        navigate('/connexion', { replace: true })
    }

    return (
        <div className={styles.app}>
            <nav className={styles.menu} aria-label="Navigation principale">
                <div className={styles.logo}>
                    <IdCard size={26} aria-hidden="true"/>
                    <span>Badge NFC</span>
                </div>
                <ul className={styles.liens}>
                    {LIENS.map((lien) => {
                        const Icone = lien.icone
                        return (
                            <li key={lien.chemin}>
                                <NavLink to={lien.chemin} end={lien.chemin === '/'} className={({ isActive }) => `${styles.lien} ${isActive ? styles.lienActif : ''}`}>
                                    <Icone size={18} aria-hidden="true"/>
                                    {lien.libelle}
                                </NavLink>
                            </li>
                        )
                    })}
                </ul>
                <div className={styles.pied}>
                    <span>Connecté : admin</span>
                    <button type="button" className={styles.deconnexion} onClick={seDeconnecter}>
                        <LogOut size={16} aria-hidden="true" />
                        Se déconnecter
                    </button>
                </div>
            </nav>
            <main className={styles.contenu}>
                <Outlet />
            </main>
        </div>
    )
}