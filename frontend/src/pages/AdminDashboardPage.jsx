import { useCallback, useEffect, useState } from 'react'
import PageHeader from '../components/PageHeader.jsx'
import Loader from '../components/Loader.jsx'
import Alert from '../components/Alert.jsx'
import CourseManager from '../components/admin/CourseManager.jsx'
import TeacherManager from '../components/admin/TeacherManager.jsx'
import { useAuth } from '../auth/AuthContext.js'
import { fetchCourses } from '../api/courseApi.js'
import { fetchTeachers } from '../api/teacherApi.js'
import { getErrorMessage } from '../api/http.js'

const TABS = [
    { id: 'courses', label: 'Kurse' },
    { id: 'teachers', label: 'Lehrkräfte' },
]

function loadAll() {
    return Promise.all([fetchTeachers(), fetchCourses()])
}

export default function AdminDashboardPage() {
    const { user } = useAuth()
    const [tab, setTab] = useState('courses')
    const [teachers, setTeachers] = useState([])
    const [courses, setCourses] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    useEffect(() => {
        let cancelled = false
        loadAll()
            .then(([teacherList, courseList]) => {
                if (cancelled) return
                setTeachers(teacherList)
                setCourses(courseList)
                setLoading(false)
            })
            .catch((err) => {
                if (cancelled) return
                setError(getErrorMessage(err, 'Daten konnten nicht geladen werden.'))
                setLoading(false)
            })
        return () => {
            cancelled = true
        }
    }, [])

    // Nach jeder Änderung Listen neu laden
    const refresh = useCallback(() => {
        loadAll()
            .then(([teacherList, courseList]) => {
                setTeachers(teacherList)
                setCourses(courseList)
            })
            .catch((err) => setError(getErrorMessage(err, 'Daten konnten nicht geladen werden.')))
    }, [])

    const totalSeats = courses.reduce((sum, course) => sum + course.capacity, 0)

    return (
        <div className="container page">
            <PageHeader eyebrow="Verwaltung" title={`Hallo, ${user.firstName}!`} subtitle="Lehrkräfte, Kurse und Stundenplan deiner Tanzschule." />

            <div className="stats">
                <div className="card stat"><span className="stat-value">{teachers.length}</span><span className="muted">Lehrkräfte</span></div>
                <div className="card stat"><span className="stat-value">{courses.length}</span><span className="muted">Kurse pro Woche</span></div>
                <div className="card stat"><span className="stat-value">{totalSeats}</span><span className="muted">Plätze gesamt</span></div>
            </div>

            <div className="tabs" role="tablist" aria-label="Verwaltungsbereiche">
                {TABS.map((t) => (
                    <button
                        key={t.id}
                        type="button"
                        role="tab"
                        aria-selected={tab === t.id}
                        className={`tab ${tab === t.id ? 'is-active' : ''}`}
                        onClick={() => setTab(t.id)}
                    >
                        {t.label}
                    </button>
                ))}
            </div>

            {loading && <Loader />}
            <Alert>{error}</Alert>

            {!loading && tab === 'courses' && (
                <CourseManager courses={courses} teachers={teachers} onChanged={refresh} />
            )}
            {!loading && tab === 'teachers' && (
                <TeacherManager teachers={teachers} courses={courses} onChanged={refresh} />
            )}
        </div>
    )
}