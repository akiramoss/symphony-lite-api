import { useEffect, useState } from 'react'
import { useParams } from 'react-router'
import { api, type User } from '../api'
import { genreLabel, instrumentLabel, levelLabel } from '../labels'
import { usePageTitle } from '../usePageTitle'

export default function MusicianPage() {
  const { id } = useParams()
  const [musician, setMusician] = useState<User | null>(null)
  usePageTitle(musician?.username ?? 'Músico')
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    let current = true
    setMusician(null)
    setError(null)
    api.musician(Number(id))
      .then((result) => { if (current) setMusician(result) })
      .catch((e: Error) => { if (current) setError(e.message) })
    return () => { current = false }
  }, [id])

  if (error) return <p className="form-error">{error}</p>
  if (!musician) return null

  return (
    <section className="narrow">
      <h1>{musician.username}</h1>
      {musician.city && <p className="flyer-place">{musician.city}</p>}
      {musician.bio && <p className="space-text">{musician.bio}</p>}
      <h2>Toca</h2>
      {musician.instruments.length === 0 ? <p className="muted">No ha indicado instrumentos.</p> : (
        <ul className="skills">
          {musician.instruments.map((skill) => (
            <li key={skill.instrument}><strong>{instrumentLabel(skill.instrument)}</strong> {levelLabel(skill.level).toLowerCase()}</li>
          ))}
        </ul>
      )}
      {musician.genres.length > 0 && (
        <>
          <h2>Géneros</h2>
          <p>{musician.genres.map(genreLabel).join(', ')}</p>
        </>
      )}
    </section>
  )
}
