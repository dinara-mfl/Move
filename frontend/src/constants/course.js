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