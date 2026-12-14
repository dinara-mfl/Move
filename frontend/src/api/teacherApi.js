import axios from 'axios'

export async function fetchTeachers() {
    const { data } = await axios.get('/api/admin/users', { params: { role: 'TEACHER' } })
    return data
}

export async function createTeacher(teacher) {
    const { data } = await axios.post('/api/admin/teachers', teacher)
    return data
}

export async function deleteTeacher(id) {
    await axios.delete(`/api/admin/teachers/${id}`)
}