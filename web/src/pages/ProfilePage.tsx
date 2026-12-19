import { useRef, useState, type FormEvent } from 'react'
import { api, ApiError, type InstrumentSkill, type SkillLevel } from '../api'

/** A row of the form keeps its React key while its instrument changes, so the select keeps the focus. */
type Row = InstrumentSkill & { key: number }
import Field from '../components/Field'
import GenrePicker from '../components/GenrePicker'
import { instrumentLabel, levelLabel } from '../labels'
import { useSession } from '../session'
import { usePageTitle } from '../usePageTitle'

export default function ProfilePage() {
  usePageTitle('Tu perfil')
  const { user, catalog, setUser } = useSession()
  const [city, setCity] = useState(user?.city ?? '')
  const [bio, setBio] = useState(user?.bio ?? '')
  const nextKey = useRef(0)
  const withKey = (skill: InstrumentSkill): Row => ({ ...skill, key: nextKey.current++ })
  const [instruments, setInstruments] = useState<Row[]>(() => (user?.instruments ?? []).map(withKey))
  const [sending, setSending] = useState(false)
  const [genres, setGenres] = useState<string[]>(user?.genres ?? [])
  const [error, setError] = useState<ApiError | null>(null)
  const [saved, setSaved] = useState(false)

  if (!user || !catalog) return null

  const unused = catalog.instruments.filter((item) => !instruments.some((skill) => skill.instrument === item))

  const update = (index: number, change: Partial<InstrumentSkill>) =>
    setInstruments((list) => list.map((skill, i) => (i === index ? { ...skill, ...change } : skill)))

  const submit = async (event: FormEvent) => {
    event.preventDefault()
    setError(null)
    setSaved(false)
    setSending(true)
    try {
      const skills = instruments.map(({ instrument, level }) => ({ instrument, level }))
      setUser(await api.saveProfile({ city: city.trim(), bio: bio.trim(), instruments: skills, genres }))
      setSaved(true)
    } catch (failure) {
      setError(failure instanceof ApiError ? failure : new ApiError(0, 'No hay conexión con Symphony.', []))
    } finally {
      setSending(false)
    }
  }

  return (
    <section className="narrow">
      <h1>Tu perfil</h1>
      <p className="lede">Lo que tocas decide qué plazas te recomendamos.</p>
      <form className="form" onSubmit={submit} noValidate>
        <Field label="Ciudad" error={error?.fieldMessage('city')}>
          <input value={city} onChange={(e) => setCity(e.target.value)} maxLength={100} />
        </Field>
        <Field label="Sobre ti" error={error?.fieldMessage('bio')} hint={`${bio.length} de 500 caracteres`}>
          <textarea value={bio} onChange={(e) => setBio(e.target.value)} maxLength={500} rows={4} />
        </Field>

        <fieldset className="instruments">
          <legend className="field-label">Instrumentos</legend>
          {instruments.length === 0 && <p className="muted">Añade al menos uno para recibir recomendaciones.</p>}
          {instruments.map((skill, index) => (
            <div key={skill.key} className="instrument-row">
              <select aria-label="Instrumento" value={skill.instrument} onChange={(e) => update(index, { instrument: e.target.value })}>
                {[skill.instrument, ...unused].map((item) => <option key={item} value={item}>{instrumentLabel(item)}</option>)}
              </select>
              <select aria-label="Nivel" value={skill.level} onChange={(e) => update(index, { level: e.target.value as SkillLevel })}>
                {catalog.levels.map((level) => <option key={level} value={level}>{levelLabel(level)}</option>)}
              </select>
              <button type="button" className="link-button" onClick={() => setInstruments((list) => list.filter((_, i) => i !== index))}>
                Quitar
              </button>
            </div>
          ))}
          {unused.length > 0 && (
            <button type="button" className="button-quiet"
              onClick={() => setInstruments((list) => [...list, withKey({ instrument: unused[0], level: 'BEGINNER' })])}>
              Añadir instrumento
            </button>
          )}
          {error?.fieldMessage('instruments') && <p className="field-error">{error.fieldMessage('instruments')}</p>}
        </fieldset>

        <GenrePicker options={catalog.genres} value={genres} onChange={setGenres} />

        {error && error.needsGeneralMessage(['city', 'bio', 'instruments']) && <p className="form-error" role="alert">{error.message}</p>}
        {saved && <p className="saved" role="status">Perfil guardado.</p>}
        <button type="submit" className="button" disabled={sending}>Guardar perfil</button>
      </form>
    </section>
  )
}
