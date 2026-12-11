import { NavLink, Outlet, useNavigate } from "react-router"
import { effacerToken } from "../auth/token"

export default function Layout() {
    const navigate = useNavigate()

    function seDeconnecter() {
        effacerToken()
        navigate('/connexion', { replace: true })
    }
    return (
        <div>
            <nav>
                <NavLink to="/" end>Tableau de bord</NavLink>
                {'  |  '}
                <NavLink to="/journal">journal</NavLink>
                {'  |  '}
                <NavLink to="/pointages">Pointages</NavLink>
                <button type="button" onClick={seDeconnecter}>Logout</button>
            </nav>
            <main>
                <Outlet />
            </main>
        </div>
    )
}