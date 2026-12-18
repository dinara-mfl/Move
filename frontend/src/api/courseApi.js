import axios from 'axios'

export async function fetchCourses() {
    const { data } = await axios.get('/api/courses')
    return data
}

export async function createCourse(course) {
    const { data } = await axios.post('/api/admin/courses', course)
    return data
}

export async function updateCourse(id, course) {
    const { data } = await axios.put(`/api/admin/courses/${id}`, course)
    return data
}

export async function deleteCourse(id) {
    await axios.delete(`/api/admin/courses/${id}`)
}

export async function fetchMyCourses() {
    const { data } = await axios.get('/api/teacher/courses')
    return data
}

export async function fetchCourse(id) {
    const { data } = await axios.get(`/api/courses/${id}`)
    return data
}