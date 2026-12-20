import { Link } from 'react-router'

/** Asks before any analytics (REQ-WEB-008): both choices weigh the same. */
export default function ConsentBanner({ onChoose }: { onChoose: (accepted: boolean) => void }) {
  return (
    <section className="consent" role="region" aria-label="Cookies y analítica">
      <p>
        ¿Nos dejas medir qué páginas se visitan con PostHog para mejorar Symphony? Usa cookies y no guarda tu nombre
        ni tu email. Sin tu permiso no se activa. <Link to="/privacidad">Más información</Link>
      </p>
      <div className="consent-actions">
        <button type="button" className="button" onClick={() => onChoose(true)}>Aceptar</button>
        <button type="button" className="button" onClick={() => onChoose(false)}>Rechazar</button>
      </div>
    </section>
  )
}
