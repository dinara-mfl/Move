import { useState } from 'react'
import { Link, NavLink } from 'react-router-dom'
import Logo from './Logo.jsx'
import { CloseIcon, MenuIcon, MoonIcon, SunIcon } from './Icons.jsx'
import { useTheme } from '../context/ThemeContext.js'

const links = [
    { to: '/kurse', label: 'Kurse' },
    { to: '/stundenplan', label: 'Stundenplan' },
]

export default function Navbar() {
    const { theme, toggleTheme } = useTheme()
    const [open, setOpen] = useState(false)
    const close = () => setOpen(false)

    return (
        <header className="navbar">
            <div className="container navbar-inner">
                <Logo />

                <nav className={`nav-links ${open ? 'is-open' : ''}`} aria-label="Hauptnavigation">
                    {links.map((link) => (
                        <NavLink key={link.to} to={link.to} className="nav-link" onClick={close}>
                            {link.label}
                        </NavLink>
                    ))}
                    <div className="nav-actions-mobile">
                        <Link to="/login" className="btn btn-ghost" onClick={close}>Anmelden</Link>
                        <Link to="/registrieren" className="btn btn-primary" onClick={close}>Registrieren</Link>
                    </div>
                </nav>

                <div className="nav-actions">
                    <button
                        type="button"
                        className="icon-btn"
                        onClick={toggleTheme}
                        aria-label={theme === 'dark' ? 'Helles Design aktivieren' : 'Dunkles Design aktivieren'}
                        title={theme === 'dark' ? 'Helles Design' : 'Dunkles Design'}
                    >
                        {theme === 'dark' ? <SunIcon /> : <MoonIcon />}
                    </button>
                    <Link to="/login" className="btn btn-ghost hide-mobile">Anmelden</Link>
                    <Link to="/registrieren" className="btn btn-primary hide-mobile">Registrieren</Link>
                    <button
                        type="button"
                        className="icon-btn show-mobile"
                        onClick={() => setOpen((v) => !v)}
                        aria-label={open ? 'Menü schließen' : 'Menü öffnen'}
                        aria-expanded={open}
                    >
                        {open ? <CloseIcon /> : <MenuIcon />}
                    </button>
                </div>
            </div>
        </header>
    )
}