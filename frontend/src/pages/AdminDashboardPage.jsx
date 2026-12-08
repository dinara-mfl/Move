import PageHeader from '../components/PageHeader.jsx'
import ComingSoon from '../components/ComingSoon.jsx'
import { useAuth } from '../auth/AuthContext.js'

export default function AdminDashboardPage() {
    const { user } = useAuth()

    return (
        <div className="container page">
            <PageHeader eyebrow="Verwaltung" title={`Hallo, ${user.firstName}!`} subtitle="Lehrer:innen, Kurse, Stundenplan, Abos und Statistiken." />
            <ComingSoon text="Hier entsteht die Verwaltung deiner Tanzschule." />
        </div>
    )
}