export const WEEKDAYS = [
    { value: 'MONDAY', label: 'Montag', short: 'Mo' },
    { value: 'TUESDAY', label: 'Dienstag', short: 'Di' },
    { value: 'WEDNESDAY', label: 'Mittwoch', short: 'Mi' },
    { value: 'THURSDAY', label: 'Donnerstag', short: 'Do' },
    { value: 'FRIDAY', label: 'Freitag', short: 'Fr' },
    { value: 'SATURDAY', label: 'Samstag', short: 'Sa' },
    { value: 'SUNDAY', label: 'Sonntag', short: 'So' },
]

export const LEVELS = [
    { value: 'BEGINNER', label: 'Anfänger:innen' },
    { value: 'INTERMEDIATE', label: 'Mittelstufe' },
    { value: 'ADVANCED', label: 'Fortgeschrittene' },
]

export const DANCE_STYLES = ['Salsa', 'Bachata', 'Hip-Hop', 'Ballett', 'Contemporary', 'Jazz', 'Tango', 'Kizomba']

export function weekdayLabel(value) {
    return WEEKDAYS.find((day) => day.value === value)?.label ?? value
}

export function levelLabel(value) {
    return LEVELS.find((level) => level.value === value)?.label ?? value
}

export function formatSchedule(course) {
    const day = WEEKDAYS.find((d) => d.value === course.weekday)?.short ?? ''
    return `${day} ${course.startTime} · ${course.durationMinutes} Min.`
}

function toMinutes(time) {
    const [hours, minutes] = time.split(':').map(Number)
    return hours * 60 + minutes
}

function formatMinutes(total) {
    const hours = String(Math.floor(total / 60)).padStart(2, '0')
    const minutes = String(total % 60).padStart(2, '0')
    return `${hours}:${minutes}`
}

export function formatTimeRange(course) {
    const start = toMinutes(course.startTime)
    return `${course.startTime}–${formatMinutes(start + course.durationMinutes)}`
}

export function todayWeekday() {
    return WEEKDAYS[(new Date().getDay() + 6) % 7].value
}

const DATE_FORMAT = new Intl.DateTimeFormat('de-DE', {
    weekday: 'short',
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
})

export function formatDate(isoDate) {
    return DATE_FORMAT.format(new Date(`${isoDate}T00:00:00`))
}

export function isUpcoming(booking) {
    return new Date(`${booking.date}T${booking.startTime}:00`) > new Date()
}