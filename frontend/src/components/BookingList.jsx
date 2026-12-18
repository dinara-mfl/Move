import ConfirmButton from './admin/ConfirmButton.jsx'
import { formatDate, formatTimeRange } from '../constants/course.js'

export default function BookingList({ bookings, onCancel }) {
    return (
        <ul className="booking-list">
            {bookings.map((booking) => (
                <li key={booking.id} className={`card booking ${booking.status === 'CANCELLED' ? 'is-cancelled' : ''}`}>
                    <div className="booking-date">
                        <strong>{formatDate(booking.date)}</strong>
                        <span className="muted small">{formatTimeRange(booking)} Uhr</span>
                    </div>
                    <div className="booking-info">
                        <strong>{booking.courseTitle}</strong>
                        <span className="muted small">{booking.room} · {booking.teacherName}</span>
                    </div>
                    <div className="booking-actions">
                        {booking.status === 'CANCELLED' && <span className="badge">Storniert</span>}
                        {onCancel && booking.status === 'BOOKED' && (
                            <ConfirmButton
                                label="Stornieren"
                                confirmLabel="Ja, stornieren"
                                onConfirm={() => onCancel(booking)}
                            />
                        )}
                    </div>
                </li>
            ))}
        </ul>
    )
}