import { useState } from 'react'
import Alert from '../Alert.jsx'
import { getErrorMessage } from '../../api/http.js'
import { DANCE_STYLES, LEVELS, WEEKDAYS } from '../../constants/course.js'

const EMPTY = {
    title: '',
    style: '',
    level: 'BEGINNER',
    description: '',
    teacherId: '',
    weekday: 'MONDAY',
    startTime: '18:00',
    durationMinutes: 60,
    room: '',
    capacity: 12,
}

function toFormValues(course) {
    if (!course) return EMPTY
    return {
        title: course.title,
        style: course.style,
        level: course.level,
        description: course.description ?? '',
        teacherId: course.teacherId,
        weekday: course.weekday,
        startTime: course.startTime,
        durationMinutes: course.durationMinutes,
        room: course.room,
        capacity: course.capacity,
    }
}

export default function CourseForm({ course, teachers, onSubmit, onCancel }) {
    const [form, setForm] = useState(() => toFormValues(course))
    const [error, setError] = useState('')
    const [submitting, setSubmitting] = useState(false)

    const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value })

    const handleSubmit = (e) => {
        e.preventDefault()
        setError('')
        setSubmitting(true)
        const payload = {
            ...form,
            durationMinutes: Number(form.durationMinutes),
            capacity: Number(form.capacity),
        }
        onSubmit(payload).catch((err) => {
            setError(getErrorMessage(err, 'Kurs konnte nicht gespeichert werden.'))
            setSubmitting(false)
        })
    }

    return (
        <form className="card admin-form" onSubmit={handleSubmit}>
            <h3>{course ? 'Kurs bearbeiten' : 'Neuer Kurs'}</h3>
            <Alert>{error}</Alert>

            {teachers.length === 0 && (
                <Alert>Lege zuerst eine Lehrkraft an, bevor du einen Kurs erstellst.</Alert>
            )}

            <div className="form-grid">
                <label className="field field-wide">
                    <span>Titel</span>
                    <input name="title" value={form.title} onChange={handleChange} maxLength={80}
                           placeholder="z. B. Salsa für Einsteiger:innen" required />
                </label>
                <label className="field">
                    <span>Tanzstil</span>
                    <input name="style" value={form.style} onChange={handleChange} list="dance-styles" maxLength={40} required />
                    <datalist id="dance-styles">
                        {DANCE_STYLES.map((s) => <option key={s} value={s} />)}
                    </datalist>
                </label>
                <label className="field">
                    <span>Level</span>
                    <select name="level" value={form.level} onChange={handleChange}>
                        {LEVELS.map((l) => <option key={l.value} value={l.value}>{l.label}</option>)}
                    </select>
                </label>
                <label className="field">
                    <span>Lehrkraft</span>
                    <select name="teacherId" value={form.teacherId} onChange={handleChange} required>
                        <option value="">Bitte wählen…</option>
                        {teachers.map((t) => (
                            <option key={t.id} value={t.id}>{t.firstName} {t.lastName}</option>
                        ))}
                    </select>
                </label>
                <label className="field">
                    <span>Raum</span>
                    <input name="room" value={form.room} onChange={handleChange} maxLength={40} placeholder="z. B. Saal 1" required />
                </label>
                <label className="field">
                    <span>Wochentag</span>
                    <select name="weekday" value={form.weekday} onChange={handleChange}>
                        {WEEKDAYS.map((d) => <option key={d.value} value={d.value}>{d.label}</option>)}
                    </select>
                </label>
                <label className="field">
                    <span>Startzeit</span>
                    <input type="time" name="startTime" value={form.startTime} onChange={handleChange} required />
                </label>
                <label className="field">
                    <span>Dauer (Minuten)</span>
                    <input type="number" name="durationMinutes" value={form.durationMinutes} onChange={handleChange}
                           min={30} max={240} step={15} required />
                </label>
                <label className="field">
                    <span>Plätze</span>
                    <input type="number" name="capacity" value={form.capacity} onChange={handleChange} min={1} max={50} required />
                </label>
                <label className="field field-wide">
                    <span>Beschreibung</span>
                    <textarea name="description" value={form.description} onChange={handleChange} rows={3} maxLength={500}
                              placeholder="Was erwartet die Teilnehmer:innen?" />
                </label>
            </div>

            <div className="form-actions">
                <button type="button" className="btn btn-ghost" onClick={onCancel}>Abbrechen</button>
                <button type="submit" className="btn btn-primary" disabled={submitting || teachers.length === 0}>
                    {submitting ? 'Wird gespeichert…' : 'Speichern'}
                </button>
            </div>
        </form>
    )
}