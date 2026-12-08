export default function Loader({ text = 'Wird geladen…' }) {
    return (
        <output className="loader" aria-live="polite">
            <span className="spinner" aria-hidden="true" />
            <span className="muted">{text}</span>
        </output>
    )
}