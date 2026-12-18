import { useState } from 'react'

export default function ConfirmButton({ label = 'Löschen', confirmLabel = 'Ja, löschen', onConfirm }) {    const [confirming, setConfirming] = useState(false)
    const [busy, setBusy] = useState(false)

    const reset = () => {
        setBusy(false)
        setConfirming(false)
    }

    const handleConfirm = () => {
        setBusy(true)
        onConfirm().then(reset, reset)
    }

    if (!confirming) {
        return (
            <button type="button" className="btn btn-sm btn-ghost-danger" onClick={() => setConfirming(true)}>
                {label}
            </button>
        )
    }

    return (
        <span className="confirm-group">
      <button type="button" className="btn btn-sm btn-danger" onClick={handleConfirm} disabled={busy}>
        {busy ? '…' : confirmLabel}
      </button>
      <button type="button" className="btn btn-sm btn-ghost" onClick={() => setConfirming(false)} disabled={busy}>
        Abbrechen
      </button>
    </span>
    )
}