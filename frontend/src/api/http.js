import axios from 'axios'

const CSRF_HEADER = 'X-CSRF-TOKEN'

export async function loadCsrfToken() {
    const { data } = await axios.get('/api/auth/csrf')
    axios.defaults.headers.common[CSRF_HEADER] = data.token
    return data.token
}

axios.interceptors.response.use(
    (response) => response,
    async (error) => {
        const request = error.config
        const isWriteRequest = request && request.method !== 'get'

        if (error.response?.status === 403 && isWriteRequest && !request.csrfRetried) {
            request.csrfRetried = true
            const token = await loadCsrfToken()
            request.headers.set(CSRF_HEADER, token)
            return axios(request)
        }
        throw error
    },
)

export function getErrorMessage(error, fallback = 'Etwas ist schiefgelaufen. Bitte versuche es erneut.') {
    return error.response?.data?.message ?? fallback
}