import { formatTimeRange, levelLabel } from '../constants/course.js'

export default function ScheduleEntry({ course }) {
    return (
        <article className={`schedule-entry level-${course.level.toLowerCase()}`} title={levelLabel(course.level)}>
            <span className="schedule-time">{formatTimeRange(course)}</span>
            <h3>{course.title}</h3>
            <span className="muted small">{course.room} · {course.teacherName}</span>
        </article>
    )
}