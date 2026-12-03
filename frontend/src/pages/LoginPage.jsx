import { useState } from 'react'
import { Link } from 'react-router-dom'

export default function LoginPage() {
    const [form, setForm] = useState({ email: '', password: '' })

    const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value })

    const handleSubmit = (e) => {
        e.preventDefault()
        // Tag 3: Anbindung an /api/auth/login
    }

    return (
        <div className="auth-page">
            <form className="card auth-card" onSubmit={handleSubmit}>
                <h1>Willkommen zurück</h1>
                <p className="muted">Melde dich an, um deine Kurse zu verwalten.</p>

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

                <button type="submit" className="btn btn-primary btn-block">Anmelden</button>
                <p className="auth-switch muted">
                    Noch kein Konto? <Link to="/registrieren">Jetzt registrieren</Link>
                </p>
            </form>
        </div>
    )
}