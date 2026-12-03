import { useState } from 'react'
import { Link } from 'react-router-dom'

export default function RegisterPage() {
    const [form, setForm] = useState({ firstName: '', lastName: '', email: '', password: '' })

    const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value })

    const handleSubmit = (e) => {
        e.preventDefault()
        // Tag 3: Anbindung an /api/auth/register
    }

    return (
        <div className="auth-page">
            <form className="card auth-card" onSubmit={handleSubmit}>
                <h1>Konto erstellen</h1>
                <p className="muted">Starte deine Tanzreise – kostenlos und in einer Minute.</p>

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
                           minLength={8} autoComplete="new-password" required />
                    <small className="hint">Mindestens 8 Zeichen</small>
                </label>

                <button type="submit" className="btn btn-primary btn-block">Registrieren</button>
                <p className="auth-switch muted">
                    Schon registriert? <Link to="/login">Zur Anmeldung</Link>
                </p>
            </form>
        </div>
    )
}