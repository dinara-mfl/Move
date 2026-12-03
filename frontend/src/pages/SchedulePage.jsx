import PageHeader from '../components/PageHeader.jsx'
import ComingSoon from '../components/ComingSoon.jsx'

export default function SchedulePage() {
    return (
        <div className="container page">
            <PageHeader eyebrow="Wochenplan" title="Stundenplan" subtitle="Alle Termine der Woche auf einen Blick." />
            <ComingSoon text="Der Stundenplan mit Buchungsfunktion folgt in Kürze." />
        </div>
    )
}