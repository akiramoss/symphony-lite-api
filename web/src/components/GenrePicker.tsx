import type { Genre } from '../api'
import { genreLabel } from '../labels'

interface GenrePickerProps {
  options: Genre[]
  value: Genre[]
  onChange: (genres: Genre[]) => void
}

export default function GenrePicker({ options, value, onChange }: GenrePickerProps) {
  const toggle = (genre: Genre) =>
    onChange(value.includes(genre) ? value.filter((item) => item !== genre) : [...value, genre])

  return (
    <fieldset className="chips">
      <legend className="field-label">Géneros</legend>
      {options.map((genre) => (
        <label key={genre} className={value.includes(genre) ? 'chip is-on' : 'chip'}>
          <input type="checkbox" checked={value.includes(genre)} onChange={() => toggle(genre)} />
          {genreLabel(genre)}
        </label>
      ))}
    </fieldset>
  )
}
