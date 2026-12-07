import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { useAuth } from './AuthContext.js'
import { homePathFor } from './roles.js'
import Loader from '../components/Loader.jsx'

export default function ProtectedRoute({ allowedRoles }) {
    const { user, loading } = useAuth()
    const location = useLocation()

    if (loading) {
        return <Loader />
    }

    if (!user) {
        return <Navigate to="/login" replace state={{ from: location.pathname }} />
    }

    if (allowedRoles && !allowedRoles.includes(user.role)) {
        return <Navigate to={homePathFor(user)} replace />
    }

    return <Outlet />
}