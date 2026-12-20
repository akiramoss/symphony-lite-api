export type Instrument = string
export type SkillLevel = 'BEGINNER' | 'INTERMEDIATE' | 'ADVANCED' | 'PROFESSIONAL'
export type Genre = string
export type SpaceType = 'BAND' | 'JAM_SESSION' | 'PROJECT'

export interface InstrumentSkill { instrument: Instrument; level: SkillLevel }

export interface User {
  id: number
  username: string
  email?: string
  city: string | null
  bio: string | null
  instruments: InstrumentSkill[]
  genres: Genre[]
}

export interface Member { id: number; username: string }
export interface Position { id: number; instrument: Instrument; minLevel: SkillLevel }

export interface Space {
  id: number
  name: string
  description: string
  type: SpaceType
  city: string | null
  genres: Genre[]
  owner: Member
  members: Member[]
  openPositions: Position[]
  createdAt: string
}

export interface Page<T> { items: T[]; page: number; size: number; totalItems: number; totalPages: number }

export interface Catalog { instruments: Instrument[]; levels: SkillLevel[]; genres: Genre[]; spaceTypes: SpaceType[] }

export interface AuthResponse { token: string; tokenType: string; expiresAt: string; user: User }

export interface FieldError { field: string; message: string }

/** Error answered by the API, in its common error format. */
export class ApiError extends Error {
  readonly status: number
  readonly fields: FieldError[]

  constructor(status: number, message: string, fields: FieldError[]) {
    super(message)
    this.status = status
    this.fields = fields
  }

  fieldMessage(field: string): string | undefined {
    return this.fields.find((error) => error.field === field)?.message
  }

  /** The general message must be shown unless every invalid field is shown next to its input. */
  needsGeneralMessage(shownFields: string[]): boolean {
    return this.fields.length === 0 || this.fields.some((error) => !shownFields.includes(error.field))
  }
}

const TOKEN_KEY = 'symphony.token'

export function storedToken(): string | null {
  try {
    return localStorage.getItem(TOKEN_KEY)
  } catch {
    return null
  }
}

export function storeToken(token: string | null) {
  try {
    if (token) localStorage.setItem(TOKEN_KEY, token)
    else localStorage.removeItem(TOKEN_KEY)
  } catch {
    // Storage can be unavailable (private mode); the session then lasts until reload.
  }
}

let onUnauthorized: () => void = () => {}

export function setUnauthorizedHandler(handler: () => void) {
  onUnauthorized = handler
}

async function request<T>(method: string, path: string, body?: unknown): Promise<T> {
  const headers: Record<string, string> = {}
  const token = storedToken()
  if (token) headers.Authorization = `Bearer ${token}`
  if (body !== undefined) headers['Content-Type'] = 'application/json'

  const response = await fetch(`/api${path}`, {
    method,
    headers,
    body: body === undefined ? undefined : JSON.stringify(body),
  })

  if (response.ok) {
    return (await response.json()) as T
  }

  let fields: FieldError[] = []
  try {
    const error = await response.json()
    fields = (error.errors ?? []).map((field: FieldError) => ({ ...field, message: fieldMessage(field.message) }))
  } catch {
    // Not the API's error format (for example the API is down behind the proxy).
  }
  if (response.status === 401 && token) onUnauthorized()
  throw new ApiError(response.status, errorMessage(response.status, method, path, response.headers.get('Retry-After')), fields)
}

/** The API answers in English; the web explains each error in Spanish from its status and the action. */
function errorMessage(status: number, method: string, path: string, retryAfter: string | null): string {
  switch (status) {
    case 400: return 'Revisa los datos marcados.'
    case 401: return path === '/auth/login' ? 'El email o la contraseña no son correctos.' : 'Tu sesión ha caducado. Vuelve a entrar.'
    case 403: return 'Solo el dueño del space puede hacer esto.'
    case 404: return 'Lo que buscas ya no existe.'
    case 409:
      if (path === '/auth/register') return 'Ese email o ese nombre de usuario ya están en uso.'
      if (path.endsWith('/join')) return 'Ya eres miembro de este space.'
      if (path.endsWith('/leave')) return 'No puedes salir de este space: o eres su dueño o ya no eres miembro.'
      return 'Esto choca con datos que ya existen.'
    case 429: {
      const minutes = Math.max(1, Math.ceil(Number(retryAfter ?? 60) / 60))
      return `Demasiados intentos fallidos. Vuelve a probar dentro de ${minutes} ${minutes === 1 ? 'minuto' : 'minutos'}.`
    }
    default:
      return method === 'GET' ? 'No se ha podido cargar. Inténtalo de nuevo en un momento.' : 'No se ha podido guardar. Inténtalo de nuevo en un momento.'
  }
}

function fieldMessage(message: string): string {
  if (/must not be (blank|null|empty)|is required/.test(message)) return 'Este campo es obligatorio.'
  if (/well-formed email/.test(message)) return 'Escribe un email válido.'
  if (/bytes in UTF-8/.test(message)) return 'Es demasiado larga.'
  if (/size must be between/.test(message)) {
    const [, min, max] = message.match(/between (\d+) and (\d+)/) ?? []
    if (min === '0') return `Como mucho ${max} caracteres.`
    return Number(max) > 100000 ? `Al menos ${min} caracteres.` : `Entre ${min} y ${max} caracteres.`
  }
  if (/repeat an instrument/.test(message)) return 'No repitas un instrumento.'
  return 'Este valor no es válido.'
}

function query(params: Record<string, string | number | undefined>): string {
  const search = new URLSearchParams()
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== '') search.set(key, String(value))
  })
  const text = search.toString()
  return text ? `?${text}` : ''
}

export interface SpaceFilters { type?: string; genre?: string; instrument?: string; city?: string; page?: number }

export interface SpaceInput {
  name: string
  description: string
  type: SpaceType
  city: string
  genres: Genre[]
  openPositions: { instrument: Instrument; minLevel: SkillLevel }[]
}

export interface ProfileInput { city: string; bio: string; instruments: InstrumentSkill[]; genres: Genre[] }

export const api = {
  register: (username: string, email: string, password: string, website = '') =>
    request<AuthResponse>('POST', '/auth/register', { username, email, password, website }),
  login: (email: string, password: string) => request<AuthResponse>('POST', '/auth/login', { email, password }),
  me: () => request<User>('GET', '/users/me'),
  musician: (id: number) => request<User>('GET', `/users/${id}`),
  saveProfile: (profile: ProfileInput) => request<User>('PUT', '/users/me/profile', profile),
  catalog: () => request<Catalog>('GET', '/catalog'),
  searchSpaces: (filters: SpaceFilters) => request<Page<Space>>('GET', `/spaces${query({ ...filters, size: 24 })}`),
  topSpaces: () => request<Space[]>('GET', '/spaces/top'),
  trendingSpaces: (hours: number) => request<Space[]>('GET', `/spaces/trending?hours=${hours}`),
  recommendedSpaces: () => request<Space[]>('GET', '/spaces/recommended'),
  space: (id: number) => request<Space>('GET', `/spaces/${id}`),
  createSpace: (space: SpaceInput) => request<Space>('POST', '/spaces', space),
  join: (id: number) => request<Space>('POST', `/spaces/${id}/join`),
  leave: (id: number) => request<Space>('POST', `/spaces/${id}/leave`),
  addPosition: (id: number, instrument: Instrument, minLevel: SkillLevel) =>
    request<Space>('POST', `/spaces/${id}/positions`, { instrument, minLevel }),
  closePosition: (id: number, positionId: number) => request<Space>('DELETE', `/spaces/${id}/positions/${positionId}`),
}
