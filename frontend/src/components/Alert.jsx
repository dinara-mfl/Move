export default function Alert({ type = 'error', children }) {
    if (!children) return null

    const className = `alert alert-${type}`

    if (type === 'error') {
        return <div className={className} role="alert">{children}</div>
    }
    return <output className={className}>{children}</output>
}