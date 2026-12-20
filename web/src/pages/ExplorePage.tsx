import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { api, type Page, type Space, type SpaceFilters } from '../api'
import CatalogGate from '../components/CatalogGate'
import InstrumentPicker from '../components/InstrumentPicker'
import SpaceFlyer from '../components/SpaceFlyer'
import { genreLabel, spaceTypeLabel } from '../labels'
import { useSession } from '../session'
import { usePageTitle } from '../usePageTitle'

type View = 'recent' | 'top' | 'trending'

const VIEWS: { id: View; label: string }[] = [
  { id: 'recent', label: 'Recientes' },
  { id: 'trending', label: 'En tendencia hoy' },
  { id: 'top', label: 'Más populares' },
]

export default function ExplorePage() {
  usePageTitle()
  const { catalog, user, ready } = useSession()
  const [view, setView] = useState<View>('recent')
  const [filters, setFilters] = useState<SpaceFilters>({})
  const [city, setCity] = useState('')
  const [page, setPage] = useState<Page<Space> | null>(null)
  const [ranking, setRanking] = useState<Space[] | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    // A slower answer for earlier filters must not replace the answer for the current ones.
    let current = true
    setError(null)
    if (view === 'recent') {
      api.searchSpaces(filters)
        .then((result) => { if (current) setPage(result) })
        .catch((e: Error) => { if (current) setError(e.message) })
    } else {
      setRanking(null)
      const load = view === 'top' ? api.topSpaces() : api.trendingSpaces(24)
      load
        .then((result) => { if (current) setRanking(result) })
        .catch((e: Error) => { if (current) setError(e.message) })
    }
    return () => { current = false }
  }, [view, filters])

  const setFilter = (key: keyof SpaceFilters, value: string) =>
    setFilters((current) => ({ ...current, [key]: value || undefined, page: 0 }))

  const spaces = view === 'recent' ? page?.items : ranking

  return (
    <>
      <section className="intro intro-staff">
        <h1>Se busca batería. Y bajista. Y tú.</h1>
        <p className="lede">Bandas, jam sessions y proyectos que buscan músicos. Arranca la tira del instrumento que tocas.</p>
        {ready && !user && (
          <p className="intro-actions">
            <Link to="/registro" className="button">Crea tu cuenta</Link>
            <span className="muted">Gratis. Dices qué tocas y en «Para ti» ves las plazas que encajan contigo.</span>
          </p>
        )}
      </section>

      <div className="views" role="group" aria-label="Qué spaces ver">
        {VIEWS.map((item) => (
          <button
            key={item.id}
            type="button"
            aria-pressed={view === item.id}
            className={view === item.id ? 'view is-on' : 'view'}
            onClick={() => setView(item.id)}
          >
            {item.label}
          </button>
        ))}
      </div>

      {view === 'recent' && <CatalogGate>{catalog && (
        <>
        <InstrumentPicker
          options={catalog.instruments}
          value={filters.instrument}
          onChange={(instrument) => setFilter('instrument', instrument ?? '')}
        />
        <form className="filters" onSubmit={(event) => { event.preventDefault(); setFilter('city', city.trim()) }}>
          <label>
            <span className="field-label">Tipo</span>
            <select value={filters.type ?? ''} onChange={(e) => setFilter('type', e.target.value)}>
              <option value="">Todos</option>
              {catalog.spaceTypes.map((type) => <option key={type} value={type}>{spaceTypeLabel(type)}</option>)}
            </select>
          </label>
          <label>
            <span className="field-label">Género</span>
            <select value={filters.genre ?? ''} onChange={(e) => setFilter('genre', e.target.value)}>
              <option value="">Todos</option>
              {catalog.genres.map((genre) => <option key={genre} value={genre}>{genreLabel(genre)}</option>)}
            </select>
          </label>
          <label>
            <span className="field-label">Ciudad</span>
            <input value={city} onChange={(e) => setCity(e.target.value)} onBlur={() => setFilter('city', city.trim())} placeholder="Madrid" />
          </label>
        </form>
        </>
      )}</CatalogGate>}

      {error && <p className="form-error" role="alert">{error}</p>}

      {spaces && spaces.length === 0 && (
        <p className="empty">
          {view === 'recent'
            ? 'Ningún space encaja con estos filtros. Prueba a quitar alguno o crea el tuyo.'
            : 'Todavía nadie se ha unido a ningún space en este periodo.'}
        </p>
      )}

      {spaces && spaces.length > 0 && (
        <div className="board">
          {spaces.map((space) => <SpaceFlyer key={space.id} space={space} />)}
        </div>
      )}

      {view === 'recent' && page && page.totalPages > 1 && (
        <nav className="pager" aria-label="Páginas">
          <button type="button" className="button-quiet" disabled={page.page === 0}
            onClick={() => setFilters((f) => ({ ...f, page: page.page - 1 }))}>Anteriores</button>
          <span>Página {page.page + 1} de {page.totalPages}</span>
          <button type="button" className="button-quiet" disabled={page.page + 1 >= page.totalPages}
            onClick={() => setFilters((f) => ({ ...f, page: page.page + 1 }))}>Siguientes</button>
        </nav>
      )}
    </>
  )
}
