import { Link } from 'react-router-dom'
import { CalendarIcon, ChartIcon, ChatIcon, TicketIcon } from '../components/Icons.jsx'

const features = [
    { icon: <CalendarIcon />, title: 'Smart Booking', text: 'Buche Kurse in Sekunden. Ist ein Kurs voll, kommst du automatisch auf die Warteliste.' },
    { icon: <TicketIcon />, title: 'Flexible Abos', text: 'Wähle dein Abo, bezahle online und behalte deine restlichen Stunden immer im Blick.' },
    { icon: <ChatIcon />, title: 'Echtzeit-Chat', text: 'Schreib direkt mit deinen Lehrer:innen und deiner Kursgruppe – ohne Umwege.' },
    { icon: <ChartIcon />, title: 'Dein Fortschritt', text: 'Sieh, wie oft du trainiert hast, und bleib motiviert – Woche für Woche.' },
]

const steps = [
    { nr: '01', title: 'Konto anlegen', text: 'Registriere dich kostenlos in weniger als einer Minute.' },
    { nr: '02', title: 'Abo wählen', text: 'Such dir das passende Abo aus – von Schnupperkurs bis Flatrate.' },
    { nr: '03', title: 'Loslegen', text: 'Buche deine erste Stunde und komm einfach vorbei.' },
]

export default function HomePage() {
    return (
        <>
            <section className="hero">
                <div className="hero-glow" aria-hidden="true" />
                <div className="container hero-inner">
                    <span className="eyebrow">Tanzschule · Online-Buchung</span>
                    <h1 className="hero-title">
                        Finde deinen <span className="text-gradient">Rhythmus.</span>
                    </h1>
                    <p className="hero-subtitle">
                        Salsa, Hip-Hop, Ballett oder Contemporary – buche deine Kurse, verwalte dein Abo
                        und bleib mit deinen Lehrer:innen in Kontakt. Alles an einem Ort.
                    </p>
                    <div className="hero-actions">
                        <Link to="/registrieren" className="btn btn-primary btn-lg">Jetzt starten</Link>
                        <Link to="/kurse" className="btn btn-secondary btn-lg">Kurse ansehen</Link>
                    </div>
                </div>
            </section>

            <section className="section">
                <div className="container">
                    <div className="section-head">
                        <span className="eyebrow">Warum Move</span>
                        <h2>Alles, was deine Tanzschule braucht</h2>
                    </div>
                    <div className="grid grid-4">
                        {features.map((f) => (
                            <article key={f.title} className="card feature-card">
                                <div className="feature-icon">{f.icon}</div>
                                <h3>{f.title}</h3>
                                <p className="muted">{f.text}</p>
                            </article>
                        ))}
                    </div>
                </div>
            </section>

            <section className="section section-alt">
                <div className="container">
                    <div className="section-head">
                        <span className="eyebrow">So funktioniert&apos;s</span>
                        <h2>In drei Schritten auf die Tanzfläche</h2>
                    </div>
                    <div className="grid grid-3">
                        {steps.map((s) => (
                            <div key={s.nr} className="step">
                                <span className="step-nr">{s.nr}</span>
                                <h3>{s.title}</h3>
                                <p className="muted">{s.text}</p>
                            </div>
                        ))}
                    </div>
                </div>
            </section>
        </>
    )
}