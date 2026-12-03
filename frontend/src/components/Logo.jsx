import { Link } from 'react-router-dom'

export default function Logo() {
    return (
        <Link to="/" className="logo" aria-label="Move – zur Startseite">
            <span className="logo-mark">M</span>
            <span className="logo-text">move</span>
        </Link>
    )
}