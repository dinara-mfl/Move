import { useState } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext.js'
import { homePathFor } from '../auth/roles.js'
import { getErrorMessage } from '../api/http.js'
import Alert from '../components/Alert.jsx'

export default function LoginPage() {
    const { user, login } = useAuth()
    const navigate = useNavigate()
    const location = useLocation()
    const [form, setForm] = useState({ email: '', password: '' })
    const [error, setError] = useState('')
    const [submitting, setSubmitting] = useState(false)

    if (user) {
        return <Navigate to={homePathFor(user)} replace />
    }

    const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value })

    const handleSubmit = (e) => {
        e.preventDefault()
        setError('')
        setSubmitting(true)
        login(form.email, form.password)
            .then((loggedInUser) =>
                navigate(location.state?.from ?? homePathFor(loggedInUser), { replace: true }),
            )
            .catch((err) => {
                setError(getErrorMessage(err, 'Anmeldung fehlgeschlagen.'))
                setSubmitting(false)
            })
    }

    return (
        <div className="auth-page">
            <form className="card auth-card" onSubmit={handleSubmit}>
                <h1>Willkommen zurück</h1>
                <p className="muted">Melde dich an, um deine Kurse zu verwalten.</p>

                <Alert>{error}</Alert>

                <label className="field">
                    <span>E-Mail</span>
                    <input type="email" name="email" value={form.email} onChange={handleChange}
                           placeholder="name@beispiel.de" autoComplete="email" required />
                </label>
                <label className="field">
                    <span>Passwort</span>
                    <input type="password" name="password" value={form.password} onChange={handleChange}
                           placeholder="••••••••" autoComplete="current-password" required />
                </label>

                <button type="submit" className="btn btn-primary btn-block" disabled={submitting}>
                    {submitting ? 'Wird angemeldet…' : 'Anmelden'}
                </button>
                <p className="auth-switch muted">
                    Noch kein Konto? <Link to="/registrieren">Jetzt registrieren</Link>
                </p>
            </form>
        </div>
    )
}