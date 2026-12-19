// @vitest-environment jsdom
import { cleanup, render, renderHook, screen, waitFor } from '@testing-library/react'
import { MemoryRouter, Route, Routes } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { api, ApiError, type Space } from './api'
import CatalogGate from './components/CatalogGate'
import MusicianPage from './pages/MusicianPage'
import SpacePage from './pages/SpacePage'
import { usePageTitle } from './usePageTitle'

vi.mock('./session', () => ({
  useSession: () => ({ user: null, catalog: null, catalogFailed: false, retryCatalog: () => {} }),
}))

const slackCapitol: Space = {
  id: 1,
  name: 'Slack Capitol',
  description: 'Banda sin fronteras',
  type: 'BAND',
  city: 'Punta del Este',
  genres: ['ROCK'],
  owner: { id: 7, username: 'Thomas Henderson' },
  members: [{ id: 7, username: 'Thomas Henderson' }],
  openPositions: [],
  createdAt: '2026-12-18T10:00:00Z',
}

function renderSpace() {
  render(
    <MemoryRouter initialEntries={['/spaces/1']}>
      <Routes><Route path="spaces/:id" element={<SpacePage />} /></Routes>
    </MemoryRouter>,
  )
}

afterEach(() => {
  cleanup()
  vi.restoreAllMocks()
  document.title = ''
})

describe('REQ-WEB-002 título de la pestaña', () => {
  it('REQ-WEB-002 sin página, la pestaña dice solo Symphony', () => {
    renderHook(() => usePageTitle())
    expect(document.title).toBe('Symphony')
  })

  it('REQ-WEB-002 la ficha de un space se titula con su nombre en cuanto carga', async () => {
    vi.spyOn(api, 'space').mockResolvedValue(slackCapitol)
    renderSpace()
    await waitFor(() => expect(document.title).toBe('Slack Capitol · Symphony'))
  })

  it('REQ-WEB-002 si el space no existe, la pestaña lleva el nombre de la sección', async () => {
    vi.spyOn(api, 'space').mockRejectedValue(new ApiError(404, 'No existe', []))
    renderSpace()
    await screen.findByText(/Este space ya no existe/)
    expect(document.title).toBe('Space · Symphony')
  })

  it('REQ-WEB-002 la ficha de un músico se titula con su nombre de usuario en cuanto carga', async () => {
    vi.spyOn(api, 'musician').mockResolvedValue({
      id: 7, username: 'Thomas Henderson', city: 'Punta del Este', bio: null, instruments: [], genres: [],
    })
    render(
      <MemoryRouter initialEntries={['/musicos/7']}>
        <Routes><Route path="musicos/:id" element={<MusicianPage />} /></Routes>
      </MemoryRouter>,
    )
    await waitFor(() => expect(document.title).toBe('Thomas Henderson · Symphony'))
  })

  it('REQ-WEB-002 una página que espera al catálogo ya tiene su título mientras carga', () => {
    document.title = 'Symphony'
    render(<CatalogGate title="Crear space"><p>formulario</p></CatalogGate>)
    expect(document.title).toBe('Crear space · Symphony')
  })
})
