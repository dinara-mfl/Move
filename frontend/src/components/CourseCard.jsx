import { ClockIcon, PinIcon, UserIcon, UsersIcon } from './Icons.jsx'
import { formatSchedule, levelLabel, weekdayLabel } from '../constants/course.js'

export default function CourseCard({ course }) {
    return (
        <article className="card course-card">
            <div className="course-card-badges">
                <span className="badge badge-primary">{course.style}</span>
                <span className="badge">{levelLabel(course.level)}</span>
            </div>

            <h3>{course.title}</h3>
            {course.description && <p className="muted course-card-text">{course.description}</p>}

            <ul className="course-meta">
                <li title={weekdayLabel(course.weekday)}><ClockIcon /> {formatSchedule(course)}</li>
                <li><PinIcon /> {course.room}</li>
                <li><UserIcon /> {course.teacherName}</li>
                <li><UsersIcon /> {course.capacity} Plätze</li>
            </ul>
        </article>
    )
}