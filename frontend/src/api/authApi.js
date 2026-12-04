import axios from 'axios'

export async function fetchCurrentUser() {
    const { data } = await axios.get('/api/auth/me')
    return data
}

export async function loginRequest(email, password) {
    const { data } = await axios.post('/api/auth/login', { email, password })
    return data
}

export async function registerRequest(form) {
    const { data } = await axios.post('/api/auth/register', form)
    return data
}

export async function logoutRequest() {
    await axios.post('/api/auth/logout')
}