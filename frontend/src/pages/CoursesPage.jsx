import { useEffect, useState } from 'react'
import PageHeader from '../components/PageHeader.jsx'
import CourseCard from '../components/CourseCard.jsx'
import Loader from '../components/Loader.jsx'
import Alert from '../components/Alert.jsx'
import ComingSoon from '../components/ComingSoon.jsx'
import { fetchCourses } from '../api/courseApi.js'
import { getErrorMessage } from '../api/http.js'

const ALL = 'Alle'

export default function CoursesPage() {
    const [courses, setCourses] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')
    const [style, setStyle] = useState(ALL)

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
                setError(getErrorMessage(err, 'Kurse konnten nicht geladen werden.'))
                setLoading(false)
            })
        return () => {
            cancelled = true
        }
    }, [])

    const styles = [ALL, ...new Set(courses.map((course) => course.style))]
    const visibleCourses = style === ALL ? courses : courses.filter((course) => course.style === style)

    return (
        <div className="container page">
            <PageHeader eyebrow="Angebot" title="Unsere Kurse" subtitle="Vom ersten Schritt bis zur Bühne – finde den Kurs, der zu dir passt." />

            {loading && <Loader text="Kurse werden geladen…" />}
            <Alert>{error}</Alert>

            {!loading && !error && courses.length === 0 && (
                <ComingSoon text="Aktuell sind noch keine Kurse eingetragen." />
            )}

            {courses.length > 0 && (
                <>
                    <fieldset className="chips">
                        <legend className="sr-only">Nach Tanzstil filtern</legend>
                        {styles.map((s) => (
                            <button
                                key={s}
                                type="button"
                                className={`chip ${s === style ? 'is-active' : ''}`}
                                aria-pressed={s === style}
                                onClick={() => setStyle(s)}
                            >
                                {s}
                            </button>
                        ))}
                    </fieldset>
                    <div className="grid grid-3">
                        {visibleCourses.map((course) => (
                            <CourseCard key={course.id} course={course} />
                        ))}
                    </div>
                </>
            )}
        </div>
    )
}