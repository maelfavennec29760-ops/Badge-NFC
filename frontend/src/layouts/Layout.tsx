import { NavLink, Outlet } from "react-router"

export default function Layout() { 
    return (
        <div>
            <nav>
                <NavLink to="/" end>Tableau de bord</NavLink>
                {'  |  '}
                <NavLink to="/journal">journal</NavLink>
                {'  |  '}
                <NavLink to="/pointages">Pointages</NavLink>
            </nav>
            <main>
                <Outlet />
            </main>
        </div>
    )
}