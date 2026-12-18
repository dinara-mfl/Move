import axios from 'axios'

export async function fetchSessions(courseId) {
    const { data } = await axios.get(`/api/courses/${courseId}/sessions`)
    return data
}

export async function fetchMyBookings() {
    const { data } = await axios.get('/api/student/bookings')
    return data
}

export async function bookSession(courseId, date) {
    const { data } = await axios.post('/api/student/bookings', { courseId, date })
    return data
}

export async function cancelBooking(id) {
    const { data } = await axios.post(`/api/student/bookings/${id}/cancel`)
    return data
}