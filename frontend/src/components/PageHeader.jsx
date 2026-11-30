export default function PageHeader({ eyebrow, title, subtitle }) {
    return (
        <div className="page-header">
            {eyebrow && <span className="eyebrow">{eyebrow}</span>}
            <h1>{title}</h1>
            {subtitle && <p className="muted">{subtitle}</p>}
        </div>
    )
}