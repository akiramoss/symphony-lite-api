import { Link, NavLink, Outlet, useNavigate } from 'react-router'
import { useSession } from '../session'
import Equalizer from './Equalizer'

export default function Layout() {
  const { user, signOut } = useSession()
  const navigate = useNavigate()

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
    </>
  )
}
