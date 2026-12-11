import { Navigate, Outlet, useLocation } from "react-router";
import { lireToken } from "./token";

// Garde : sans token, retour à la connexion, en retenant la page demandée
export default function RouteProtegee() {

    const location = useLocation()
    
    if(!lireToken()) {
        return <Navigate to="/connexion" replace state={{ depuis: location.pathname }}/>
    }

    return <Outlet />
}