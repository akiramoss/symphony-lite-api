import { useEffect, useRef, useState } from 'react'
import { Link, NavLink, Outlet, useNavigate } from 'react-router'
import { startAnalytics, stopAnalytics } from '../analytics'
import { storeConsent, storedConsent } from '../consent'
import { useSession } from '../session'
import ConsentBanner from './ConsentBanner'
import Equalizer from './Equalizer'

export default function Layout() {
  const { user, signOut } = useSession()
  const navigate = useNavigate()
  const [askingConsent, setAskingConsent] = useState(() => storedConsent() === null)
  const [reopened, setReopened] = useState(false)
  const preferences = useRef<HTMLButtonElement>(null)

  useEffect(() => {
    const consent = storedConsent()
    if (consent === 'granted') void startAnalytics()
    if (consent === 'denied') void stopAnalytics()
  }, [])

  const chooseConsent = (accepted: boolean) => {
    storeConsent(accepted ? 'granted' : 'denied')
    setAskingConsent(false)
    if (reopened) preferences.current?.focus()
    setReopened(false)
    void (accepted ? startAnalytics() : stopAnalytics())
  }

  return (
    <>
      <header className="masthead">
        <div className="brand">
          <Link to="/" className="wordmark" aria-label="Symphony, inicio">Symphony</Link>
          <Equalizer />
        </div>
        <nav aria-label="Principal">
          <NavLink to="/" end>Explorar</NavLink>
          {user && <NavLink to="/para-ti">Para ti</NavLink>}
          {user && <NavLink to="/nuevo">Crear space</NavLink>}
          {user ? (
            <>
              <NavLink to="/perfil">{user.username}</NavLink>
              <button type="button" className="link-button" onClick={() => { signOut(); navigate('/') }}>
                Salir
              </button>
            </>
          ) : (
            <>
              <NavLink to="/entrar">Entrar</NavLink>
              <NavLink to="/registro" className="nav-cta">Crear cuenta</NavLink>
            </>
          )}
        </nav>
      </header>
      <main className="page">
        <Outlet />
      </main>
      {askingConsent && <ConsentBanner onChoose={chooseConsent} takeFocus={reopened} />}
      <footer className={askingConsent ? 'colophon colophon-under-notice' : 'colophon'}>
        <nav aria-label="Información legal">
          <Link to="/privacidad">Privacidad</Link>
          <Link to="/terminos">Términos</Link>
          <button
            ref={preferences}
            type="button"
            className="link-button"
            onClick={() => { setReopened(true); setAskingConsent(true) }}
          >
            Preferencias de cookies
          </button>
        </nav>
        <p>Symphony está en beta.</p>
      </footer>
    </>
  )
}
