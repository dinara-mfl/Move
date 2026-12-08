import { useCallback, useEffect, useMemo, useState } from 'react'
import { AuthContext } from './AuthContext.js'
import { loadCsrfToken } from '../api/http.js'
import { fetchCurrentUser, loginRequest, logoutRequest, registerRequest } from '../api/authApi.js'

export default function AuthProvider({ children }) {
    const [user, setUser] = useState(null)
    const [loading, setLoading] = useState(true)

    useEffect(() => {
        let cancelled = false

        async function init() {
            let currentUser = null
            try {
                await loadCsrfToken()
                currentUser = await fetchCurrentUser()
            } catch {
                currentUser = null
            }
            if (!cancelled) {
                setUser(currentUser)
                setLoading(false)
            }
        }

        init().catch(() => {
            if (!cancelled) setLoading(false)
        })
        return () => {
            cancelled = true
        }
    }, [])

    const login = useCallback(async (email, password) => {
        const loggedInUser = await loginRequest(email, password)
        setUser(loggedInUser)
        return loggedInUser
    }, [])

    const register = useCallback(async (form) => {
        await registerRequest(form)
        const loggedInUser = await loginRequest(form.email, form.password)
        setUser(loggedInUser)
        return loggedInUser
    }, [])

    const logout = useCallback(async () => {
        try {
            await logoutRequest()
        } finally {
            setUser(null)
            await loadCsrfToken().catch(() => null)
        }
    }, [])

    const value = useMemo(
        () => ({ user, loading, login, register, logout }),
        [user, loading, login, register, logout],
    )

    return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}