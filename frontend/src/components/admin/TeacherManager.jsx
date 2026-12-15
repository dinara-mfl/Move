import { useState } from 'react'
import TeacherForm from './TeacherForm.jsx'
import ConfirmButton from './ConfirmButton.jsx'
import Alert from '../Alert.jsx'
import { PlusIcon } from '../Icons.jsx'
import { createTeacher, deleteTeacher } from '../../api/teacherApi.js'
import { getErrorMessage } from '../../api/http.js'

export default function TeacherManager({ teachers, courses, onChanged }) {
    const [formOpen, setFormOpen] = useState(false)
    const [notice, setNotice] = useState('')
    const [error, setError] = useState('')

    const courseCount = (teacherId) => courses.filter((course) => course.teacherId === teacherId).length

    const handleCreate = (values) =>
        createTeacher(values).then((teacher) => {
            setFormOpen(false)
            setError('')
            setNotice(`${teacher.firstName} ${teacher.lastName} wurde angelegt.`)
            onChanged()
        })

    const handleDelete = (teacher) =>
        deleteTeacher(teacher.id)
            .then(() => {
                setError('')
                setNotice(`${teacher.firstName} ${teacher.lastName} wurde gelöscht.`)
                onChanged()
            })
            .catch((err) => {
                setNotice('')
                setError(getErrorMessage(err, 'Lehrkraft konnte nicht gelöscht werden.'))
            })

    return (
        <section className="admin-section">
            <div className="section-toolbar">
                <h2>Lehrkräfte</h2>
                {!formOpen && (
                    <button type="button" className="btn btn-primary" onClick={() => setFormOpen(true)}>
                        <PlusIcon /> Lehrkraft anlegen
                    </button>
                )}
            </div>

            <Alert type="success">{notice}</Alert>
            <Alert>{error}</Alert>

            {formOpen && <TeacherForm onSubmit={handleCreate} onCancel={() => setFormOpen(false)} />}

            {teachers.length === 0 ? (
                <p className="muted empty-text">Noch keine Lehrkräfte angelegt.</p>
            ) : (
                <div className="table-wrap">
                    <table className="table">
                        <thead>
                        <tr>
                            <th scope="col">Name</th>
                            <th scope="col">E-Mail</th>
                            <th scope="col">Kurse</th>
                            <th scope="col"><span className="sr-only">Aktionen</span></th>
                        </tr>
                        </thead>
                        <tbody>
                        {teachers.map((teacher) => (
                            <tr key={teacher.id}>
                                <td><strong>{teacher.firstName} {teacher.lastName}</strong></td>
                                <td className="muted">{teacher.email}</td>
                                <td>{courseCount(teacher.id)}</td>
                                <td className="table-actions">
                                    <ConfirmButton onConfirm={() => handleDelete(teacher)} />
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