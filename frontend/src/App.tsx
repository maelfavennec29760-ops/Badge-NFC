import { Route, Routes } from 'react-router'
import Layout from './layouts/Layout'
import TableauDeBord from './pages/TableauDeBord'
import Journal from './pages/Journal'
import Pointages from './pages/Pointages'
import Connexion from './pages/Connexion'
import Utilisateurs from './pages/Utilisateurs'
import Encodage from './pages/Encodage'
import GroupesRoles from './pages/GroupesRoles'
import ZonesPortes from './pages/ZonesPortes'
import PageIntrouvable from './pages/PageIntrouvable'
import RouteProtegee from './auth/RouteProtegee'


export default function App() {
  return(
    <Routes>
        {/* La connexion s'affiche seule, sans le menu */}
        <Route path='/connexion' element={<Connexion/>} />
        <Route element={<RouteProtegee />}>
        {/* Toutes les pages de l'appli partagent le même layout */}
          <Route element={<Layout />}>
            <Route index element={<TableauDeBord/>} />
            <Route path="utilisateurs" element={<Utilisateurs/>} />
            <Route path="encodage" element={<Encodage/>} />
            <Route path="groupes" element={<GroupesRoles/>} />
            <Route path="zones" element={<ZonesPortes/>} />
            <Route path="journal" element={<Journal/>} />
            <Route path="pointages" element={<Pointages/>} />
          </Route>
        </Route>
        <Route path="*" element={<PageIntrouvable/>} />
    </Routes>
  )
}
