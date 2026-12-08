import { createContext, useContext } from 'react'

export const AuthContext = createContext({
    user: null,
    loading: true,
    login: async () => {},
    register: async () => {},
    logout: async () => {},
})

export function useAuth() {
    return useContext(AuthContext)
}