import type { Genre, Instrument, SkillLevel, SpaceType } from './api'

const INSTRUMENTS: Record<string, string> = {
  VOCALS: 'Voz', GUITAR: 'Guitarra', BASS: 'Bajo', DRUMS: 'Batería', KEYBOARD: 'Teclado', PIANO: 'Piano',
  VIOLIN: 'Violín', CELLO: 'Violonchelo', DOUBLE_BASS: 'Contrabajo', SAXOPHONE: 'Saxofón', TRUMPET: 'Trompeta',
  TROMBONE: 'Trombón', FLUTE: 'Flauta', CLARINET: 'Clarinete', PERCUSSION: 'Percusión', DJ: 'DJ',
  PRODUCER: 'Producción', OTHER: 'Otro instrumento',
}

const GENRES: Record<string, string> = {
  ROCK: 'Rock', POP: 'Pop', INDIE: 'Indie', METAL: 'Metal', PUNK: 'Punk', JAZZ: 'Jazz', BLUES: 'Blues',
  FUNK: 'Funk', SOUL: 'Soul', RNB: 'R&B', HIP_HOP: 'Hip hop', ELECTRONIC: 'Electrónica', REGGAE: 'Reggae',
  LATIN: 'Latina', FLAMENCO: 'Flamenco', FOLK: 'Folk', CLASSICAL: 'Clásica', COUNTRY: 'Country', OTHER: 'Otros',
}

const LEVELS: Record<SkillLevel, string> = {
  BEGINNER: 'Principiante', INTERMEDIATE: 'Intermedio', ADVANCED: 'Avanzado', PROFESSIONAL: 'Profesional',
}

const SPACE_TYPES: Record<SpaceType, string> = { BAND: 'Banda', JAM_SESSION: 'Jam session', PROJECT: 'Proyecto' }

export const instrumentLabel = (value: Instrument) => INSTRUMENTS[value] ?? value
export const genreLabel = (value: Genre) => GENRES[value] ?? value
export const levelLabel = (value: SkillLevel) => LEVELS[value] ?? value
export const spaceTypeLabel = (value: SpaceType) => SPACE_TYPES[value] ?? value

/** "Intermedio o más": the minimum level an open position asks for. */
export const minLevelLabel = (value: SkillLevel) => (value === 'BEGINNER' ? 'Cualquier nivel' : `${levelLabel(value)} o más`)

const INSTRUMENT_ICONS: Record<string, string> = {
  VOCALS: '🎤', GUITAR: '🎸', BASS: '🎸', DRUMS: '🥁', KEYBOARD: '🎹', PIANO: '🎹', VIOLIN: '🎻', CELLO: '🎻',
  DOUBLE_BASS: '🎻', SAXOPHONE: '🎷', TRUMPET: '🎺', TROMBONE: '🎺', FLUTE: '🪈', CLARINET: '🪈',
  PERCUSSION: '🪘', DJ: '🎧', PRODUCER: '🎛️', OTHER: '🎶',
}

/** Decorative glyph shown next to the instrument's name, never instead of it. */
export const instrumentIcon = (value: Instrument) => INSTRUMENT_ICONS[value] ?? '🎶'

const LEVEL_ORDER: SkillLevel[] = ['BEGINNER', 'INTERMEDIATE', 'ADVANCED', 'PROFESSIONAL']

/** Same rule as the API: a musician can take a position if their level is at least the one it asks for. */
export const levelReaches = (level: SkillLevel, minLevel: SkillLevel) =>
  LEVEL_ORDER.indexOf(level) >= LEVEL_ORDER.indexOf(minLevel)
