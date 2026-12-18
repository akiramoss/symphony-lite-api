import type { Instrument } from '../api'
import { instrumentIcon, instrumentLabel } from '../labels'

interface InstrumentPickerProps {
  options: Instrument[]
  value: Instrument | undefined
  onChange: (instrument: Instrument | undefined) => void
}

/** One-click filter by the instrument a space is looking for; clicking the chosen one clears it. */
export default function InstrumentPicker({ options, value, onChange }: InstrumentPickerProps) {
  return (
    <fieldset className="instrument-picker">
      <legend className="field-label">Buscan</legend>
      <div className="instrument-strip">
        <button type="button" className="instrument-pill" aria-pressed={value === undefined} onClick={() => onChange(undefined)}>
          <span aria-hidden="true">🎼</span> Cualquiera
        </button>
        {options.map((instrument) => (
          <button
            key={instrument}
            type="button"
            className="instrument-pill"
            aria-pressed={value === instrument}
            onClick={() => onChange(value === instrument ? undefined : instrument)}
          >
            <span aria-hidden="true">{instrumentIcon(instrument)}</span> {instrumentLabel(instrument)}
          </button>
        ))}
      </div>
    </fieldset>
  )
}
