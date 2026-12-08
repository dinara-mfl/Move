import PageHeader from '../components/PageHeader.jsx'
import ComingSoon from '../components/ComingSoon.jsx'
import { useAuth } from '../auth/AuthContext.js'

export default function StudentDashboardPage() {
    const { user } = useAuth()

    return (
        <div className="container page">
            <PageHeader eyebrow="Mein Bereich" title={`Hallo, ${user.firstName}!`} subtitle="Deine Buchungen, dein Abo und deine Nachrichten." />
            <ComingSoon text="Hier siehst du bald deine nächsten Stunden und dein Abo." />
        </div>
    )
}