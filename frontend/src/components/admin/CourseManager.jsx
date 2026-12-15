import { useState } from 'react'
import CourseForm from './CourseForm.jsx'
import ConfirmButton from './ConfirmButton.jsx'
import Alert from '../Alert.jsx'
import { PlusIcon } from '../Icons.jsx'
import { createCourse, deleteCourse, updateCourse } from '../../api/courseApi.js'
import { getErrorMessage } from '../../api/http.js'
import { formatSchedule, levelLabel } from '../../constants/course.js'

export default function CourseManager({ courses, teachers, onChanged }) {
    const [editing, setEditing] = useState(null)
    const [notice, setNotice] = useState('')
    const [error, setError] = useState('')

    const isNew = editing === 'new'

    const handleSave = (values) => {
        const request = isNew ? createCourse(values) : updateCourse(editing.id, values)
        return request.then((saved) => {
            setEditing(null)
            setError('')
            setNotice(`„${saved.title}“ wurde ${isNew ? 'angelegt' : 'gespeichert'}.`)
            onChanged()
        })
    }

    const handleDelete = (course) =>
        deleteCourse(course.id)
            .then(() => {
                setError('')
                setNotice(`„${course.title}“ wurde gelöscht.`)
                onChanged()
            })
            .catch((err) => {
                setNotice('')
                setError(getErrorMessage(err, 'Kurs konnte nicht gelöscht werden.'))
            })

    return (
        <section className="admin-section">
            <div className="section-toolbar">
                <h2>Kurse & Stundenplan</h2>
                {editing === null && (
                    <button type="button" className="btn btn-primary" onClick={() => setEditing('new')}>
                        <PlusIcon /> Kurs anlegen
                    </button>
                )}
            </div>

            <Alert type="success">{notice}</Alert>
            <Alert>{error}</Alert>

            {editing !== null && (
                <CourseForm
                    key={isNew ? 'new' : editing.id}
                    course={isNew ? null : editing}
                    teachers={teachers}
                    onSubmit={handleSave}
                    onCancel={() => setEditing(null)}
                />
            )}

            {courses.length === 0 ? (
                <p className="muted empty-text">Noch keine Kurse angelegt.</p>
            ) : (
                <div className="table-wrap">
                    <table className="table">
                        <thead>
                        <tr>
                            <th scope="col">Kurs</th>
                            <th scope="col">Level</th>
                            <th scope="col">Lehrkraft</th>
                            <th scope="col">Termin</th>
                            <th scope="col">Raum</th>
                            <th scope="col">Plätze</th>
                            <th scope="col"><span className="sr-only">Aktionen</span></th>
                        </tr>
                        </thead>
                        <tbody>
                        {courses.map((course) => (
                            <tr key={course.id}>
                                <td>
                                    <strong>{course.title}</strong>
                                    <div className="muted small">{course.style}</div>
                                </td>
                                <td>{levelLabel(course.level)}</td>
                                <td>{course.teacherName}</td>
                                <td className="nowrap">{formatSchedule(course)}</td>
                                <td>{course.room}</td>
                                <td>{course.capacity}</td>
                                <td className="table-actions">
                                    <button type="button" className="btn btn-sm btn-ghost" onClick={() => setEditing(course)}>
                                        Bearbeiten
                                    </button>
                                    <ConfirmButton onConfirm={() => handleDelete(course)} />
                                </td>
                            </tr>
                        ))}
                        </tbody>
                    </table>
                </div>
            )}
        </section>
    )
}