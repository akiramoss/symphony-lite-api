import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import { api, ApiError, type SkillLevel, type Space } from '../api'
import { genreLabel, instrumentLabel, levelLabel, minLevelLabel, spaceTypeLabel } from '../labels'
import { useSession } from '../session'

export default function SpacePage() {
  const { id } = useParams()
  const { user, catalog } = useSession()
  const [space, setSpace] = useState<Space | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [notFound, setNotFound] = useState(false)
  const [instrument, setInstrument] = useState('')
  const [minLevel, setMinLevel] = useState<SkillLevel>('BEGINNER')
  const [sending, setSending] = useState(false)

  useEffect(() => {
    let current = true
    setSpace(null)
    setNotFound(false)
    setError(null)
    api.space(Number(id))
      .then((result) => { if (current) setSpace(result) })
      .catch((e) => {
        if (!current) return
        if (e instanceof ApiError && e.status === 404) setNotFound(true)
        else setError(e.message)
      })
    return () => { current = false }
  }, [id])

  if (notFound) return <p className="empty">Este space ya no existe. <Link to="/">Vuelve a explorar.</Link></p>
  if (!space) return error ? <p className="form-error">{error}</p> : null

  const isOwner = user?.id === space.owner.id
  const isMember = !!user && space.members.some((member) => member.id === user.id)

  const run = (action: () => Promise<Space>) => {
    if (sending) return
    setError(null)
    setSending(true)
    action()
      .then(setSpace)
      .catch((e: Error) => setError(e.message))
      .finally(() => setSending(false))
  }

  const place = [space.city, ...space.genres.map(genreLabel)].filter(Boolean).join(', ')

  return (
    <article className="space">
      <header className="space-head">
        <p className="flyer-type">{spaceTypeLabel(space.type)}</p>
        <h1>{space.name}</h1>
        {place && <p className="flyer-place">{place}</p>}
      </header>

      <div className="space-grid">
        <section>
          <p className="space-text">{space.description}</p>

          <h2>Plazas abiertas</h2>
          {space.openPositions.length === 0 && <p className="muted">No buscan a nadie ahora mismo.</p>}
          <ul className="tabs tabs-large">
            {space.openPositions.map((position) => (
              <li key={position.id} className="tab">
                <strong>{instrumentLabel(position.instrument)}</strong>
                <span>{minLevelLabel(position.minLevel)}</span>
                {isOwner && (
                  <button type="button" className="tab-close" disabled={sending}
                    aria-label={`Cerrar la plaza de ${instrumentLabel(position.instrument).toLowerCase()}`} onClick={() => run(() => api.closePosition(space.id, position.id))}>
                    Cerrar plaza
                  </button>
                )}
              </li>
            ))}
          </ul>

          {isOwner && catalog && (
            <form
              className="inline-form"
              onSubmit={(event) => {
                event.preventDefault()
                if (instrument) run(() => api.addPosition(space.id, instrument, minLevel))
              }}
            >
              <label>
                <span className="field-label">Instrumento</span>
                <select value={instrument} onChange={(e) => setInstrument(e.target.value)} required>
                  <option value="">Elige uno</option>
                  {catalog.instruments.map((item) => <option key={item} value={item}>{instrumentLabel(item)}</option>)}
                </select>
              </label>
              <label>
                <span className="field-label">Nivel mínimo</span>
                <select value={minLevel} onChange={(e) => setMinLevel(e.target.value as SkillLevel)}>
                  {catalog.levels.map((level) => <option key={level} value={level}>{levelLabel(level)}</option>)}
                </select>
              </label>
              <button type="submit" className="button" disabled={sending}>Abrir plaza</button>
            </form>
          )}
        </section>

        <aside className="space-side">
          {!user && <p><Link to="/entrar" className="button">Entra para unirte</Link></p>}
          {user && !isMember && (
            <button type="button" className="button" disabled={sending} onClick={() => run(() => api.join(space.id))}>Unirme a este space</button>
          )}
          {isMember && !isOwner && (
            <button type="button" className="button-quiet" disabled={sending} onClick={() => run(() => api.leave(space.id))}>Salir del space</button>
          )}
          {isOwner && <p className="muted">Eres el dueño de este space.</p>}
          {error && <p className="form-error" role="alert">{error}</p>}

          <h2>Miembros</h2>
          <ul className="members">
            {space.members.map((member) => (
              <li key={member.id}>
                {user ? <Link to={`/musicos/${member.id}`}>{member.username}</Link> : member.username}
                {member.id === space.owner.id && <span className="muted"> (dueño)</span>}
              </li>
            ))}
          </ul>
        </aside>
      </div>
    </article>
  )
}
