import { SparkIcon } from './Icons.jsx'

export default function ComingSoon({ text }) {
    return (
        <div className="card empty-state">
            <div className="empty-icon"><SparkIcon /></div>
            <h3>Kommt bald</h3>
            <p className="muted">{text}</p>
        </div>
    )
}