// @vitest-environment jsdom
import { cleanup, render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import App from './App'

const session = vi.hoisted(() => ({ user: null as null | { id: number; username: string } }))

vi.mock('./session', () => ({
  useSession: () => ({ ...session, ready: true, catalog: null, catalogFailed: false, retryCatalog: () => {}, signOut: () => {} }),
}))
vi.mock('./analytics', () => ({ startAnalytics: vi.fn(), stopAnalytics: vi.fn() }))
vi.mock('./api', async (original) => {
  const actual = await original<typeof import('./api')>()
  const page = { items: [], page: 0, size: 24, totalItems: 0, totalPages: 0 }
  return { ...actual, api: { ...actual.api, searchSpaces: vi.fn(async () => page), topSpaces: vi.fn(async () => []), trendingSpaces: vi.fn(async () => []) } }
})

function renderAt(path: string) {
  render(<MemoryRouter initialEntries={[path]}><App /></MemoryRouter>)
}

afterEach(() => {
  cleanup()
  session.user = null
  document.querySelector('meta[name="robots"]')?.remove()
})

describe('REQ-WEB-010 página no encontrada', () => {
  it('REQ-WEB-010 una ruta que no existe tiene título, botón a Explorar y noindex', () => {
    renderAt('/no-existe')
    expect(screen.getByRole('heading', { level: 1, name: 'Esta página no existe' })).toBeTruthy()
    expect(screen.getByRole('link', { name: 'Explorar spaces' }).getAttribute('href')).toBe('/')
    expect(document.querySelector('meta[name="robots"]')?.getAttribute('content')).toBe('noindex')
  })

  it('REQ-WEB-010 al salir de la 404 se quita el noindex', () => {
    renderAt('/no-existe')
    cleanup()
    expect(document.querySelector('meta[name="robots"]')).toBeNull()
  })
})

describe('REQ-WEB-011 botón principal de la portada', () => {
  it('REQ-WEB-011 sin sesión la portada ofrece «Crea tu cuenta»', () => {
    renderAt('/')
    const cta = screen.getByRole('link', { name: 'Crea tu cuenta' })
    expect(cta.getAttribute('href')).toBe('/registro')
    expect(cta.className).toContain('button')
  })

  it('REQ-WEB-011 con sesión la portada no lo muestra', () => {
    session.user = { id: 1, username: 'ana' }
    renderAt('/')
    expect(screen.queryByRole('link', { name: 'Crea tu cuenta' })).toBeNull()
  })
})
