import { useEffect } from 'react'
import { Link, Navigate, Route, Routes } from 'react-router'
import CatalogGate from './components/CatalogGate'
import Layout from './components/Layout'
import { useSession } from './session'
import AuthPage from './pages/AuthPage'
import ExplorePage from './pages/ExplorePage'
import ForYouPage from './pages/ForYouPage'
import MusicianPage from './pages/MusicianPage'
import NewSpacePage from './pages/NewSpacePage'
import ProfilePage from './pages/ProfilePage'
import SpacePage from './pages/SpacePage'
import type { ReactNode } from 'react'
import PrivacyPage from './pages/PrivacyPage'
import TermsPage from './pages/TermsPage'
import { usePageTitle } from './usePageTitle'

function RequireUser({ children }: { children: ReactNode }) {
  const { user, ready } = useSession()
  if (!ready) return null
  return user ? <>{children}</> : <Navigate to="/entrar" replace />
}

export default function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<ExplorePage />} />
        <Route path="spaces/:id" element={<SpacePage />} />
        <Route path="musicos/:id" element={<RequireUser><MusicianPage /></RequireUser>} />
        <Route path="para-ti" element={<RequireUser><ForYouPage /></RequireUser>} />
        <Route path="nuevo" element={<RequireUser><CatalogGate title="Crear space"><NewSpacePage /></CatalogGate></RequireUser>} />
        <Route path="perfil" element={<RequireUser><CatalogGate title="Tu perfil"><ProfilePage /></CatalogGate></RequireUser>} />
        <Route path="entrar" element={<AuthPage mode="login" />} />
        <Route path="registro" element={<AuthPage mode="register" />} />
        <Route path="privacidad" element={<PrivacyPage />} />
        <Route path="terminos" element={<TermsPage />} />
        <Route path="*" element={<NotFound />} />
      </Route>
    </Routes>
  )
}

function NotFound() {
  usePageTitle('Página no encontrada')

  // REQ-WEB-010: search engines must not keep this page.
  useEffect(() => {
    const robots = document.createElement('meta')
    robots.name = 'robots'
    robots.content = 'noindex'
    document.head.appendChild(robots)
    return () => robots.remove()
  }, [])

  return (
    <section className="intro not-found">
      <h1>Esta página no existe</h1>
      <p className="lede">Puede que el enlace esté mal escrito o que la página se haya movido.</p>
      <Link to="/" className="button">Explorar spaces</Link>
    </section>
  )
}
