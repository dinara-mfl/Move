import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import PageHeader from '../components/PageHeader.jsx'
import Loader from '../components/Loader.jsx'
import Alert from '../components/Alert.jsx'
import ComingSoon from '../components/ComingSoon.jsx'
import BookingList from '../components/BookingList.jsx'
import { useAuth } from '../auth/AuthContext.js'
import { cancelBooking, fetchMyBookings } from '../api/bookingApi.js'
import { getErrorMessage } from '../api/http.js'
import { formatDate, isUpcoming } from '../constants/course.js'

export default function StudentDashboardPage() {
    const { user } = useAuth()
    const [bookings, setBookings] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')
    const [notice, setNotice] = useState('')

    useEffect(() => {
        let cancelled = false
        fetchMyBookings()
            .then((data) => {
                if (cancelled) return
                setBookings(data)
                setLoading(false)
            })
            .catch((err) => {
                if (cancelled) return
                setError(getErrorMessage(err, 'Buchungen konnten nicht geladen werden.'))
                setLoading(false)
            })
        return () => {
            cancelled = true
        }
    }, [])

    const handleCancel = useCallback((booking) =>
        cancelBooking(booking.id)
            .then((updated) => {
                setBookings((list) => list.map((b) => (b.id === updated.id ? updated : b)))
                setError('')
                setNotice(`Deine Buchung für „${booking.courseTitle}“ am ${formatDate(booking.date)} wurde storniert.`)
            })
            .catch((err) => {
                setNotice('')
                setError(getErrorMessage(err, 'Stornierung fehlgeschlagen.'))
            }), [])

    const upcoming = bookings.filter((b) => b.status === 'BOOKED' && isUpcoming(b))
    const history = bookings.filter((b) => !upcoming.includes(b)).toReversed()

    return (
        <div className="container page">
            <PageHeader eyebrow="Mein Bereich" title={`Hallo, ${user.firstName}!`} subtitle="Deine Buchungen auf einen Blick." />

            {loading && <Loader text="Deine Buchungen werden geladen…" />}
            <Alert type="success">{notice}</Alert>
            <Alert>{error}</Alert>

            {!loading && (
                <>
                    <div className="section-toolbar">
                        <h2 className="section-title">Nächste Stunden</h2>
                        <Link to="/kurse" className="btn btn-primary">Kurs buchen</Link>
                    </div>

                    {upcoming.length === 0 ? (
                        <ComingSoon text="Du hast noch keine Stunden gebucht. Such dir einen Kurs aus!" />
                    ) : (
                        <BookingList bookings={upcoming} onCancel={handleCancel} />
                    )}

                    {history.length > 0 && (
                        <details className="history">
                            <summary>Vergangene & stornierte Buchungen ({history.length})</summary>
                            <BookingList bookings={history} />
                        </details>
                    )}
                </>
            )}
        </div>
    )
}