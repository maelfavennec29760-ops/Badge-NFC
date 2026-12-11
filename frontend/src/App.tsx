import { Route, Routes } from 'react-router'
import Layout from './layouts/Layout'
import TableauDeBord from './pages/TableauDeBord'
import Journal from './pages/Journal'
import Pointages from './pages/Pointages'
import Connexion from './pages/Connexion'
import PageIntrouvable from './pages/PageIntrouvable'
import RouteProtegee from './auth/RouteProtegee'


export default function App() {
  return(
    <Routes>
        {/* La connexion s'affiche seule, sans le menu */}
        <Route path='/connexion' element={<Connexion/>} />
        <Route element={<RouteProtegee />}>
        {/* Toutes les pages de l'appli partage le même layout */}
          <Route element={<Layout />}>
            <Route index element={<TableauDeBord/>} />
            <Route path="journal" element={<Journal/>} />
            <Route path="pointage" element={<Pointages/>} />
          </Route>
        </Route>
        <Route path="*" element={<PageIntrouvable/>} />
    </Routes>
  )
}
