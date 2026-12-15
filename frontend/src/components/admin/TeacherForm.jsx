import { useState } from 'react'
import Alert from '../Alert.jsx'
import { getErrorMessage } from '../../api/http.js'

const EMPTY = { firstName: '', lastName: '', email: '', password: '' }

export default function TeacherForm({ onSubmit, onCancel }) {
    const [form, setForm] = useState(EMPTY)
    const [error, setError] = useState('')
    const [submitting, setSubmitting] = useState(false)

    const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value })

    const handleSubmit = (e) => {
        e.preventDefault()
        setError('')
        setSubmitting(true)
        onSubmit(form).catch((err) => {
            setError(getErrorMessage(err, 'Lehrkraft konnte nicht angelegt werden.'))
            setSubmitting(false)
        })
    }

    return (
        <form className="card admin-form" onSubmit={handleSubmit}>
            <h3>Neue Lehrkraft</h3>
            <Alert>{error}</Alert>

            <div className="form-grid">
                <label className="field">
                    <span>Vorname</span>
                    <input name="firstName" value={form.firstName} onChange={handleChange} required />
                </label>
                <label className="field">
                    <span>Nachname</span>
                    <input name="lastName" value={form.lastName} onChange={handleChange} required />
                </label>
                <label className="field">
                    <span>E-Mail</span>
                    <input type="email" name="email" value={form.email} onChange={handleChange} autoComplete="off" required />
                </label>
                <label className="field">
                    <span>Startpasswort</span>
                    <input type="password" name="password" value={form.password} onChange={handleChange}
                           minLength={8} maxLength={72} autoComplete="new-password" required />
                    <small className="hint">Mindestens 8 Zeichen – gib es der Lehrkraft persönlich weiter.</small>
                </label>
            </div>

            <div className="form-actions">
                <button type="button" className="btn btn-ghost" onClick={onCancel}>Abbrechen</button>
                <button type="submit" className="btn btn-primary" disabled={submitting}>
                    {submitting ? 'Wird angelegt…' : 'Lehrkraft anlegen'}
                </button>
            </div>
        </form>
    )
}