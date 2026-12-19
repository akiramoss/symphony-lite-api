import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { api, type Space } from '../api'
import SpaceFlyer from '../components/SpaceFlyer'
import { useSession } from '../session'
import { usePageTitle } from '../usePageTitle'

export default function ForYouPage() {
  usePageTitle('Para ti')
  const { user } = useSession()
  const [spaces, setSpaces] = useState<Space[] | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    api.recommendedSpaces().then(setSpaces).catch((e: Error) => setError(e.message))
  }, [])

  return (
    <>
      <section className="intro">
        <h1>Plazas para ti</h1>
        <p className="lede">Spaces que buscan un instrumento que tocas, a tu nivel. Primero los que comparten más géneros contigo.</p>
      </section>
      {error && <p className="form-error" role="alert">{error}</p>}
      {user && user.instruments.length === 0 && (
        <p className="empty">Aún no has dicho qué tocas. <Link to="/perfil">Añade tus instrumentos</Link> y aquí aparecerán las plazas que encajan.</p>
      )}
      {spaces && spaces.length === 0 && user && user.instruments.length > 0 && (
        <p className="empty">Ahora mismo ningún space busca tus instrumentos. <Link to="/nuevo">Crea uno</Link> y busca tú a los demás.</p>
      )}
      {spaces && spaces.length > 0 && (
        <div className="board">{spaces.map((space) => <SpaceFlyer key={space.id} space={space} />)}</div>
      )}
    </>
  )
}
