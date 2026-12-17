import { useCallback, useEffect, useState } from 'react'
import { Link, useLocation, useParams } from 'react-router-dom'
import Loader from '../components/Loader.jsx'
import Alert from '../components/Alert.jsx'
import { ClockIcon, PinIcon, UserIcon, UsersIcon } from '../components/Icons.jsx'
import { useAuth } from '../auth/AuthContext.js'
import { fetchCourse } from '../api/courseApi.js'
import { bookSession, fetchMyBookings, fetchSessions } from '../api/bookingApi.js'
import { getErrorMessage } from '../api/http.js'
import { formatDate, formatTimeRange, levelLabel, weekdayLabel } from '../constants/course.js'

function loadPageData(courseId, isStudent) {
    return Promise.all([
        fetchCourse(courseId),
        fetchSessions(courseId),
        isStudent ? fetchMyBookings() : Promise.resolve([]),
    ])
}

export default function CourseDetailPage() {
    const { courseId } = useParams()
    const location = useLocation()
    const { user } = useAuth()
    const isStudent = user?.role === 'STUDENT'

    const [course, setCourse] = useState(null)
    const [sessions, setSessions] = useState([])
    const [bookedDates, setBookedDates] = useState(new Set())
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')
    const [notice, setNotice] = useState('')
    const [busyDate, setBusyDate] = useState(null)

    const applyData = useCallback(([courseData, sessionList, myBookings]) => {
        setCourse(courseData)
        setSessions(sessionList)
        setBookedDates(new Set(
            myBookings
                .filter((b) => b.courseId === courseId && b.status === 'BOOKED')
                .map((b) => b.date),
        ))
    }, [courseId])

    useEffect(() => {
        let cancelled = false
        loadPageData(courseId, isStudent)
            .then((data) => {
                if (cancelled) return
                applyData(data)
                setLoading(false)
            })
            .catch((err) => {
                if (cancelled) return
                setError(getErrorMessage(err, 'Kurs konnte nicht geladen werden.'))
                setLoading(false)
            })
        return () => {
            cancelled = true
        }
    }, [courseId, isStudent, applyData])

    const handleBook = (date) => {
        setBusyDate(date)
        setError('')
        setNotice('')
        bookSession(courseId, date)
            .then(() => loadPageData(courseId, isStudent))
            .then((data) => {
                applyData(data)
                setNotice(`Gebucht! Wir sehen uns am ${formatDate(date)}.`)
                setBusyDate(null)
            })
            .catch((err) => {
                setError(getErrorMessage(err, 'Buchung fehlgeschlagen.'))
                setBusyDate(null)
            })
    }

    if (loading) {
        return <div className="container page"><Loader text="Kurs wird geladen…" /></div>
    }

    if (!course) {
        return (
            <div className="container page">
                <Alert>{error || 'Kurs nicht gefunden.'}</Alert>
                <Link to="/kurse" className="btn btn-secondary">Zurück zu den Kursen</Link>
            </div>
        )
    }

    return (
        <div className="container page">
            <Link to="/kurse" className="back-link">← Alle Kurse</Link>

            <div className="course-detail">
                <section className="card course-detail-info">
                    <div className="course-card-badges">
                        <span className="badge badge-primary">{course.style}</span>
                        <span className="badge">{levelLabel(course.level)}</span>
                    </div>
                    <h1>{course.title}</h1>
                    {course.description && <p className="muted">{course.description}</p>}

                    <ul className="course-meta course-meta-detail">
                        <li><ClockIcon /> {weekdayLabel(course.weekday)}s, {formatTimeRange(course)} Uhr</li>
                        <li><PinIcon /> {course.room}</li>
                        <li><UserIcon /> {course.teacherName}</li>
                        <li><UsersIcon /> max. {course.capacity} Teilnehmer:innen</li>
                    </ul>
                </section>

                <section className="card">
                    <h2 className="section-title">Nächste Termine</h2>
                    <Alert type="success">{notice}</Alert>
                    <Alert>{error}</Alert>

                    {!user && (
                        <p className="muted">
                            <Link to="/login" state={{ from: location.pathname }}>Melde dich an</Link>, um einen Termin zu buchen.
                        </p>
                    )}

                    {sessions.length === 0 ? (
                        <p className="muted">In den nächsten Wochen gibt es keine buchbaren Termine.</p>
                    ) : (
                        <ul className="session-list">
                            {sessions.map((session) => {
                                const isBooked = bookedDates.has(session.date)
                                const isFull = session.freeSeats === 0
                                return (
                                    <li key={session.date} className="session">
                                        <div>
                                            <strong>{formatDate(session.date)}</strong>
                                            <div className={`small ${isFull ? 'text-danger' : 'muted'}`}>
                                                {isFull ? 'Ausgebucht' : `${session.freeSeats} von ${session.capacity} Plätzen frei`}
                                            </div>
                                        </div>

                                        {isStudent && isBooked && <span className="badge badge-success">Gebucht ✓</span>}
                                        {isStudent && !isBooked && (
                                            <button
                                                type="button"
                                                className="btn btn-primary btn-sm"
                                                disabled={isFull || busyDate !== null}
                                                onClick={() => handleBook(session.date)}
                                            >
                                                {busyDate === session.date ? 'Wird gebucht…' : 'Buchen'}
                                            </button>
                                        )}
                                    </li>
                                )
                            })}
                        </ul>
                    )}
                </section>
            </div>
        </div>
    )
}