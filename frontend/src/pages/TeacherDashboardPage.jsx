import { useEffect, useState } from 'react'
import PageHeader from '../components/PageHeader.jsx'
import CourseCard from '../components/CourseCard.jsx'
import ComingSoon from '../components/ComingSoon.jsx'
import Loader from '../components/Loader.jsx'
import Alert from '../components/Alert.jsx'
import { useAuth } from '../auth/AuthContext.js'
import { fetchMyCourses } from '../api/courseApi.js'
import { getErrorMessage } from '../api/http.js'

export default function TeacherDashboardPage() {
    const { user } = useAuth()
    const [courses, setCourses] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    useEffect(() => {
        let cancelled = false
        fetchMyCourses()
            .then((data) => {
                if (cancelled) return
                setCourses(data)
                setLoading(false)
            })
            .catch((err) => {
                if (cancelled) return
                setError(getErrorMessage(err, 'Deine Kurse konnten nicht geladen werden.'))
                setLoading(false)
            })
        return () => {
            cancelled = true
        }
    }, [])

    const hoursPerWeek = courses.reduce((sum, c) => sum + c.durationMinutes, 0) / 60
    const seats = courses.reduce((sum, c) => sum + c.capacity, 0)

    return (
        <div className="container page">
            <PageHeader eyebrow="Lehrer:innen" title={`Hallo, ${user.firstName}!`} subtitle="Deine Kurse und Stunden im Überblick." />

            {loading && <Loader text="Deine Kurse werden geladen…" />}
            <Alert>{error}</Alert>

            {!loading && !error && (
                <>
                    <div className="stats">
                        <div className="card stat"><span className="stat-value">{courses.length}</span><span className="muted">Kurse pro Woche</span></div>
                        <div className="card stat"><span className="stat-value">{hoursPerWeek.toLocaleString('de-DE')}</span><span className="muted">Stunden pro Woche</span></div>
                        <div className="card stat"><span className="stat-value">{seats}</span><span className="muted">Plätze gesamt</span></div>
                    </div>

                    <h2 className="section-title">Meine Kurse</h2>
                    {courses.length === 0 ? (
                        <ComingSoon text="Dir sind noch keine Kurse zugewiesen. Die Verwaltung trägt dich im Stundenplan ein." />
                    ) : (
                        <div className="grid grid-3">
                            {courses.map((course) => <CourseCard key={course.id} course={course} showLink={false} />)}
                        </div>
                    )}
                </>
            )}
        </div>
    )
}