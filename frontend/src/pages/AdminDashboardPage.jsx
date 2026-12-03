import PageHeader from '../components/PageHeader.jsx'
import ComingSoon from '../components/ComingSoon.jsx'

export default function AdminDashboardPage() {
    return (
        <div className="container page">
            <PageHeader eyebrow="Verwaltung" title="Admin-Dashboard" subtitle="Lehrer:innen, Kurse, Stundenplan, Abos und Statistiken." />
            <ComingSoon text="Hier entsteht die Verwaltung deiner Tanzschule." />
        </div>
    )
}