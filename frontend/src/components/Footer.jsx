import { useEffect, useState } from 'react'
import axios from 'axios'

const YEAR = new Date().getFullYear()

export default function Footer() {
    const [apiStatus, setApiStatus] = useState('checking')

    useEffect(() => {
        axios
            .get('/api/health')
            .then((res) => setApiStatus(res.data.status === 'UP' ? 'up' : 'down'))
            .catch(() => setApiStatus('down'))
    }, [])

    const statusText = {
        checking: 'Verbindung wird geprüft…',
        up: 'Server verbunden',
        down: 'Server nicht erreichbar',
    }[apiStatus]

    return (
        <footer className="footer">
            <div className="container footer-inner">
                <span>© {YEAR} Move Tanzschule</span>
                <span className={`status-dot status-${apiStatus}`}>{statusText}</span>
            </div>
        </footer>
    )
}