import { useEffect, useState } from 'react'
import PageHeader from '../components/PageHeader.jsx'
import Loader from '../components/Loader.jsx'
import Alert from '../components/Alert.jsx'
import ScheduleEntry from '../components/ScheduleEntry.jsx'
import { fetchCourses } from '../api/courseApi.js'
import { getErrorMessage } from '../api/http.js'
import { LEVELS, WEEKDAYS, todayWeekday } from '../constants/course.js'

const ALL = ''

export default function SchedulePage() {
    const [courses, setCourses] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')
    const [style, setStyle] = useState(ALL)
    const [teacher, setTeacher] = useState(ALL)

    useEffect(() => {
        let cancelled = false
        fetchCourses()
            .then((data) => {
                if (cancelled) return
                setCourses(data)
                setLoading(false)
            })
            .catch((err) => {
                if (cancelled) return
                setError(getErrorMessage(err, 'Stundenplan konnte nicht geladen werden.'))
                setLoading(false)
            })
        return () => {
            cancelled = true
        }
    }, [])

    const styles = [...new Set(courses.map((c) => c.style))].sort((a, b) => a.localeCompare(b))
    const teachers = [...new Set(courses.map((c) => c.teacherName))].sort((a, b) => a.localeCompare(b))

    const visible = courses.filter(
        (c) => (style === ALL || c.style === style) && (teacher === ALL || c.teacherName === teacher),
    )
    const today = todayWeekday()
    const hasFilter = style !== ALL || teacher !== ALL

    return (
        <div className="container page">
            <PageHeader eyebrow="Wochenplan" title="Stundenplan" subtitle="Alle Kurse der Woche auf einen Blick." />

            {loading && <Loader text="Stundenplan wird geladen…" />}
            <Alert>{error}</Alert>

            {!loading && !error && (
                <>
                    <div className="filter-bar">
                        <label className="field">
                            <span>Tanzstil</span>
                            <select value={style} onChange={(e) => setStyle(e.target.value)}>
                                <option value={ALL}>Alle Stile</option>
                                {styles.map((s) => <option key={s} value={s}>{s}</option>)}
                            </select>
                        </label>
                        <label className="field">
                            <span>Lehrkraft</span>
                            <select value={teacher} onChange={(e) => setTeacher(e.target.value)}>
                                <option value={ALL}>Alle Lehrkräfte</option>
                                {teachers.map((t) => <option key={t} value={t}>{t}</option>)}
                            </select>
                        </label>
                        {hasFilter && (
                            <button type="button" className="btn btn-ghost" onClick={() => { setStyle(ALL); setTeacher(ALL) }}>
                                Filter zurücksetzen
                            </button>
                        )}
                    </div>

                    <ul className="level-legend" aria-label="Legende">
                        {LEVELS.map((level) => (
                            <li key={level.value}>
                                <span className={`legend-mark level-${level.value.toLowerCase()}`} aria-hidden="true" />
                                {level.label}
                            </li>
                        ))}
                    </ul>

                    <div className="schedule">
                        {WEEKDAYS.map((day) => {
                            const dayCourses = visible.filter((c) => c.weekday === day.value)
                            const isToday = day.value === today
                            return (
                                <section key={day.value} className={`schedule-day ${isToday ? 'is-today' : ''}`}>
                                    <h2 className="schedule-day-title">
                                        {day.label}
                                        {isToday && <span className="badge badge-primary">Heute</span>}
                                    </h2>
                                    {dayCourses.length === 0 ? (
                                        <p className="schedule-empty muted small">Keine Kurse</p>
                                    ) : (
                                        dayCourses.map((course) => <ScheduleEntry key={course.id} course={course} />)
                                    )}
                                </section>
                            )
                        })}
                    </div>
                </>
            )}
        </div>
    )
}