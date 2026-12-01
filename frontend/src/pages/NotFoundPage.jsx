import { Link } from 'react-router-dom'

export default function NotFoundPage() {
    return (
        <div className="container page not-found">
            <span className="not-found-code">404</span>
            <h1>Diese Seite tanzt woanders.</h1>
            <p className="muted">Die angeforderte Seite existiert nicht oder wurde verschoben.</p>
            <Link to="/" className="btn btn-primary">Zur Startseite</Link>
        </div>
    )
}