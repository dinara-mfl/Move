import { useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext.js'
import { homePathFor } from '../auth/roles.js'
import { getErrorMessage } from '../api/http.js'
import Alert from '../components/Alert.jsx'

export default function RegisterPage() {
    const { user, register } = useAuth()
    const navigate = useNavigate()
    const [form, setForm] = useState({ firstName: '', lastName: '', email: '', password: '' })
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
        register(form)
            .then((newUser) => navigate(homePathFor(newUser), { replace: true }))
            .catch((err) => {
                setError(getErrorMessage(err, 'Registrierung fehlgeschlagen.'))
                setSubmitting(false)
            })
    }

    return (
        <div className="auth-page">
            <form className="card auth-card" onSubmit={handleSubmit}>
                <h1>Konto erstellen</h1>
                <p className="muted">Starte deine Tanzreise – kostenlos und in einer Minute.</p>

                <Alert>{error}</Alert>

                <div className="field-row">
                    <label className="field">
                        <span>Vorname</span>
                        <input name="firstName" value={form.firstName} onChange={handleChange} autoComplete="given-name" required />
                    </label>
                    <label className="field">
                        <span>Nachname</span>
                        <input name="lastName" value={form.lastName} onChange={handleChange} autoComplete="family-name" required />
                    </label>
                </div>
                <label className="field">
                    <span>E-Mail</span>
                    <input type="email" name="email" value={form.email} onChange={handleChange}
                           placeholder="name@beispiel.de" autoComplete="email" required />
                </label>
                <label className="field">
                    <span>Passwort</span>
                    <input type="password" name="password" value={form.password} onChange={handleChange}
                           minLength={8} maxLength={72} autoComplete="new-password" required />
                    <small className="hint">Mindestens 8 Zeichen</small>
                </label>

                <button type="submit" className="btn btn-primary btn-block" disabled={submitting}>
                    {submitting ? 'Konto wird erstellt…' : 'Registrieren'}
                </button>
                <p className="auth-switch muted">
                    Schon registriert? <Link to="/login">Zur Anmeldung</Link>
                </p>
            </form>
        </div>
    )
}