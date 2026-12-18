import { Route, Routes } from 'react-router-dom'
import Layout from './components/Layout.jsx'
import ProtectedRoute from './auth/ProtectedRoute.jsx'
import HomePage from './pages/HomePage.jsx'
import CoursesPage from './pages/CoursesPage.jsx'
import SchedulePage from './pages/SchedulePage.jsx'
import LoginPage from './pages/LoginPage.jsx'
import RegisterPage from './pages/RegisterPage.jsx'
import StudentDashboardPage from './pages/StudentDashboardPage.jsx'
import TeacherDashboardPage from './pages/TeacherDashboardPage.jsx'
import AdminDashboardPage from './pages/AdminDashboardPage.jsx'
import NotFoundPage from './pages/NotFoundPage.jsx'
import CourseDetailPage from './pages/CourseDetailPage.jsx'

export default function App() {
    return (
        <Routes>
            <Route element={<Layout />}>
                <Route path="/" element={<HomePage />} />
                <Route path="/kurse" element={<CoursesPage />} />
                <Route path="/kurse/:courseId" element={<CourseDetailPage />} />
                <Route path="/stundenplan" element={<SchedulePage />} />
                <Route path="/login" element={<LoginPage />} />
                <Route path="/registrieren" element={<RegisterPage />} />

                <Route element={<ProtectedRoute allowedRoles={['STUDENT']} />}>
                    <Route path="/mein-bereich" element={<StudentDashboardPage />} />
                </Route>
                <Route element={<ProtectedRoute allowedRoles={['TEACHER']} />}>
                    <Route path="/lehrer" element={<TeacherDashboardPage />} />
                </Route>
                <Route element={<ProtectedRoute allowedRoles={['ADMIN']} />}>
                    <Route path="/admin" element={<AdminDashboardPage />} />
                </Route>

                <Route path="*" element={<NotFoundPage />} />
            </Route>
        </Routes>
    )
}