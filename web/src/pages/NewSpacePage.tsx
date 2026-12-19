import { useRef, useState, type FormEvent } from 'react'
import { useNavigate } from 'react-router'
import { api, ApiError, type SkillLevel, type SpaceType } from '../api'
import Field from '../components/Field'
import GenrePicker from '../components/GenrePicker'
import { instrumentLabel, levelLabel, spaceTypeLabel } from '../labels'
import { useSession } from '../session'
import { usePageTitle } from '../usePageTitle'

interface DraftPosition { key: number; instrument: string; minLevel: SkillLevel }

export default function NewSpacePage() {
  usePageTitle('Crear space')
  const { user, catalog } = useSession()
  const navigate = useNavigate()
  const [name, setName] = useState('')
  const [description, setDescription] = useState('')
  const [type, setType] = useState<SpaceType>('BAND')
  const [city, setCity] = useState(user?.city ?? '')
  const [genres, setGenres] = useState<string[]>([])
  const [positions, setPositions] = useState<DraftPosition[]>([])
  const [error, setError] = useState<ApiError | null>(null)
  const [sending, setSending] = useState(false)
  const nextKey = useRef(0)

  if (!catalog) return null

  const submit = async (event: FormEvent) => {
    event.preventDefault()
    if (sending) return
    setError(null)
    setSending(true)
    try {
      const openPositions = positions.map(({ instrument, minLevel }) => ({ instrument, minLevel }))
      const space = await api.createSpace({ name: name.trim(), description: description.trim(), type, city: city.trim(), genres, openPositions })
      navigate(`/spaces/${space.id}`)
    } catch (failure) {
      setError(failure instanceof ApiError ? failure : new ApiError(0, 'No hay conexión con Symphony.', []))
      setSending(false)
    }
  }

  return (
    <section className="narrow">
      <h1>Crea un space</h1>
      <p className="lede">Cuenta qué hacéis y abre una plaza por cada instrumento que os falta.</p>
      <form className="form" onSubmit={submit} noValidate>
        <fieldset className="chips">
          <legend className="field-label">Tipo</legend>
          {catalog.spaceTypes.map((item) => (
            <label key={item} className={type === item ? 'chip is-on' : 'chip'}>
              <input type="radio" name="type" checked={type === item} onChange={() => setType(item)} />
              {spaceTypeLabel(item)}
            </label>
          ))}
        </fieldset>
        <Field label="Nombre" error={error?.fieldMessage('name')}>
          <input value={name} onChange={(e) => setName(e.target.value)} maxLength={100} required />
        </Field>
        <Field label="Descripción" error={error?.fieldMessage('description')} hint="Qué tocáis, cuándo ensayáis, qué buscáis.">
          <textarea value={description} onChange={(e) => setDescription(e.target.value)} maxLength={1000} rows={5} required />
        </Field>
        <Field label="Ciudad" error={error?.fieldMessage('city')}>
          <input value={city} onChange={(e) => setCity(e.target.value)} maxLength={100} />
        </Field>
        <GenrePicker options={catalog.genres} value={genres} onChange={setGenres} />

        <fieldset className="instruments">
          <legend className="field-label">Plazas abiertas</legend>
          {positions.map((position, index) => (
            <div key={position.key} className="instrument-row">
              <select aria-label="Instrumento" value={position.instrument}
                onChange={(e) => setPositions((list) => list.map((p, i) => (i === index ? { ...p, instrument: e.target.value } : p)))}>
                {catalog.instruments.map((item) => <option key={item} value={item}>{instrumentLabel(item)}</option>)}
              </select>
              <select aria-label="Nivel mínimo" value={position.minLevel}
                onChange={(e) => setPositions((list) => list.map((p, i) => (i === index ? { ...p, minLevel: e.target.value as SkillLevel } : p)))}>
                {catalog.levels.map((level) => <option key={level} value={level}>{levelLabel(level)} o más</option>)}
              </select>
              <button type="button" className="link-button" onClick={() => setPositions((list) => list.filter((_, i) => i !== index))}>
                Quitar
              </button>
            </div>
          ))}
          <button type="button" className="button-quiet"
            onClick={() => setPositions((list) => [...list, { key: nextKey.current++, instrument: catalog.instruments[0], minLevel: 'BEGINNER' }])}>
            Abrir una plaza
          </button>
        </fieldset>

        {error && error.needsGeneralMessage(['name', 'description', 'city']) && <p className="form-error" role="alert">{error.message}</p>}
        <button type="submit" className="button" disabled={sending}>Publicar space</button>
      </form>
    </section>
  )
}
