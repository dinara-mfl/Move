import PageHeader from '../components/PageHeader.jsx'
import ComingSoon from '../components/ComingSoon.jsx'

export default function TeacherDashboardPage() {
    return (
        <div className="container page">
            <PageHeader eyebrow="Lehrer:innen" title="Meine Kurse" subtitle="Deine Stunden und Teilnehmer:innen im Überblick." />
            <ComingSoon text="Hier kannst du bald Anwesenheit erfassen und mit deinen Schüler:innen chatten." />
        </div>
    )
}