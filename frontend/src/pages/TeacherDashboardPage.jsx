import PageHeader from '../components/PageHeader.jsx'
import ComingSoon from '../components/ComingSoon.jsx'
import { useAuth } from '../auth/AuthContext.js'

export default function TeacherDashboardPage() {
    const { user } = useAuth()

    return (
        <div className="container page">
            <PageHeader eyebrow="Lehrer:innen" title={`Hallo, ${user.firstName}!`} subtitle="Deine Stunden und Teilnehmer:innen im Überblick." />
            <ComingSoon text="Hier kannst du bald Anwesenheit erfassen und mit deinen Schüler:innen chatten." />
        </div>
    )
}