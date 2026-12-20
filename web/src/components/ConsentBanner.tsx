import { useEffect, useRef } from 'react'
import { Link } from 'react-router'

/** Asks before any analytics (REQ-WEB-008): both choices weigh the same. */
export default function ConsentBanner({ onChoose, takeFocus }: { onChoose: (accepted: boolean) => void; takeFocus: boolean }) {
  const first = useRef<HTMLButtonElement>(null)

  // Opened from «Preferencias de cookies», the focus moves to the notice so keyboard users land on it.
  useEffect(() => {
    if (takeFocus) first.current?.focus()
  }, [takeFocus])

  return (
    <section className="consent" role="region" aria-label="Cookies y analítica">
      <p>
        ¿Nos dejas medir qué páginas se visitan con PostHog para mejorar Symphony? Usa cookies y no guarda tu nombre
        ni tu email. Sin tu permiso no se activa. <Link to="/privacidad">Más información</Link>
      </p>
      <div className="consent-actions">
        <button ref={first} type="button" className="button" onClick={() => onChoose(true)}>Aceptar</button>
        <button type="button" className="button" onClick={() => onChoose(false)}>Rechazar</button>
      </div>
    </section>
  )
}
