import PageHeader from '../components/PageHeader.jsx'
import ComingSoon from '../components/ComingSoon.jsx'

export default function CoursesPage() {
    return (
        <div className="container page">
            <PageHeader eyebrow="Angebot" title="Unsere Kurse" subtitle="Vom ersten Schritt bis zur Bühne – finde den Kurs, der zu dir passt." />
            <ComingSoon text="Hier erscheinen bald alle Kurse mit Stil, Level und Lehrer:in." />
        </div>
    )
}