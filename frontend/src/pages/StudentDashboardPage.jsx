import PageHeader from '../components/PageHeader.jsx'
import ComingSoon from '../components/ComingSoon.jsx'

export default function StudentDashboardPage() {
    return (
        <div className="container page">
            <PageHeader eyebrow="Mein Bereich" title="Hallo!" subtitle="Deine Buchungen, dein Abo und deine Nachrichten." />
            <ComingSoon text="Hier siehst du bald deine nächsten Stunden und dein Abo." />
        </div>
    )
}