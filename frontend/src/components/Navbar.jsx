import { useState } from 'react'
import { Link, NavLink, useNavigate } from 'react-router-dom'
import Logo from './Logo.jsx'
import { CloseIcon, LogoutIcon, MenuIcon, MoonIcon, SunIcon } from './Icons.jsx'
import { useTheme } from '../context/ThemeContext.js'
import { useAuth } from '../auth/AuthContext.js'
import { ROLE_HOME, ROLE_LABEL } from '../auth/roles.js'

const publicLinks = [
    { to: '/kurse', label: 'Kurse' },
    { to: '/stundenplan', label: 'Stundenplan' },
]

const roleLinkLabel = {
    STUDENT: 'Mein Bereich',
    TEACHER: 'Meine Kurse',
    ADMIN: 'Verwaltung',
}

export default function Navbar() {
    const { theme, toggleTheme } = useTheme()
    const { user, logout } = useAuth()
    const navigate = useNavigate()
    const [open, setOpen] = useState(false)
    const close = () => setOpen(false)

    const links = user
        ? [...publicLinks, { to: ROLE_HOME[user.role], label: roleLinkLabel[user.role] }]
        : publicLinks

    const handleLogout = () => {
        close()
        logout()
            .then(() => navigate('/'))
            .catch(() => navigate('/'))
    }

    const initials = user ? `${user.firstName[0] ?? ''}${user.lastName[0] ?? ''}`.toUpperCase() : ''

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
                        {user ? (
                            <button type="button" className="btn btn-secondary" onClick={handleLogout}>
                                <LogoutIcon /> Abmelden
                            </button>
                        ) : (
                            <>
                                <Link to="/login" className="btn btn-ghost" onClick={close}>Anmelden</Link>
                                <Link to="/registrieren" className="btn btn-primary" onClick={close}>Registrieren</Link>
                            </>
                        )}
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

                    {user ? (
                        <>
                            <div className="user-chip hide-mobile" title={user.email}>
                                <span className="avatar" aria-hidden="true">{initials}</span>
                                <span className="user-chip-text">
                  <strong>{user.firstName}</strong>
                  <small>{ROLE_LABEL[user.role]}</small>
                </span>
                            </div>
                            <button
                                type="button"
                                className="icon-btn hide-mobile"
                                onClick={handleLogout}
                                aria-label="Abmelden"
                                title="Abmelden"
                            >
                                <LogoutIcon />
                            </button>
                        </>
                    ) : (
                        <>
                            <Link to="/login" className="btn btn-ghost hide-mobile">Anmelden</Link>
                            <Link to="/registrieren" className="btn btn-primary hide-mobile">Registrieren</Link>
                        </>
                    )}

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