// @vitest-environment jsdom
import { cleanup, fireEvent, render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import Layout from './components/Layout'
import { startAnalytics, stopAnalytics } from './analytics'
import PrivacyPage from './pages/PrivacyPage'
import TermsPage from './pages/TermsPage'

vi.mock('./analytics', () => ({ startAnalytics: vi.fn(), stopAnalytics: vi.fn() }))
vi.mock('./session', () => ({
  useSession: () => ({ user: null, catalog: null, catalogFailed: false, retryCatalog: () => {}, signOut: () => {} }),
}))

function renderLayout() {
  render(<MemoryRouter><Layout /></MemoryRouter>)
}

beforeEach(() => {
  localStorage.clear()
  vi.mocked(startAnalytics).mockClear()
  vi.mocked(stopAnalytics).mockClear()
})

afterEach(cleanup)

describe('REQ-WEB-008 consentimiento de cookies', () => {
  it('REQ-WEB-008 sin decisión se ve el aviso con Aceptar y Rechazar y la analítica no arranca', () => {
    renderLayout()
    expect(screen.getByRole('button', { name: 'Aceptar' })).toBeTruthy()
    expect(screen.getByRole('button', { name: 'Rechazar' })).toBeTruthy()
    expect(startAnalytics).not.toHaveBeenCalled()
  })

  it('REQ-WEB-008 al aceptar arranca la analítica, se guarda la decisión y el aviso desaparece', () => {
    renderLayout()
    fireEvent.click(screen.getByRole('button', { name: 'Aceptar' }))
    expect(startAnalytics).toHaveBeenCalledTimes(1)
    expect(localStorage.getItem('symphony.consent')).toBe('granted')
    expect(screen.queryByRole('button', { name: 'Aceptar' })).toBeNull()
  })

  it('REQ-WEB-008 al rechazar no arranca, se para y se borra lo que hubiera, y se guarda la decisión', () => {
    renderLayout()
    fireEvent.click(screen.getByRole('button', { name: 'Rechazar' }))
    expect(startAnalytics).not.toHaveBeenCalled()
    expect(stopAnalytics).toHaveBeenCalledTimes(1)
    expect(localStorage.getItem('symphony.consent')).toBe('denied')
  })

  it('REQ-WEB-008 con el consentimiento ya dado arranca al cargar y no muestra el aviso', () => {
    localStorage.setItem('symphony.consent', 'granted')
    renderLayout()
    expect(startAnalytics).toHaveBeenCalledTimes(1)
    expect(screen.queryByRole('button', { name: 'Aceptar' })).toBeNull()
  })

  it('REQ-WEB-008 «Preferencias de cookies» del pie vuelve a abrir el aviso', () => {
    localStorage.setItem('symphony.consent', 'denied')
    renderLayout()
    expect(screen.queryByRole('button', { name: 'Aceptar' })).toBeNull()
    fireEvent.click(screen.getByRole('button', { name: 'Preferencias de cookies' }))
    expect(screen.getByRole('button', { name: 'Aceptar' })).toBeTruthy()
  })
})

describe('REQ-WEB-007 privacidad y términos', () => {
  it('REQ-WEB-007 el pie enlaza la privacidad y los términos', () => {
    renderLayout()
    expect(screen.getByRole('link', { name: 'Privacidad' }).getAttribute('href')).toBe('/privacidad')
    expect(screen.getByRole('link', { name: 'Términos' }).getAttribute('href')).toBe('/terminos')
  })

  it('REQ-WEB-007 la política de privacidad nombra a los proveedores, los derechos y el contacto', () => {
    render(<MemoryRouter><PrivacyPage /></MemoryRouter>)
    expect(screen.getByRole('heading', { level: 1, name: 'Política de privacidad' })).toBeTruthy()
    const text = document.body.textContent ?? ''
    for (const word of ['Render', 'PostHog', 'supresión', 'Agencia Española de Protección de Datos', 'Contacto']) {
      expect(text).toContain(word)
    }
  })

  it('REQ-WEB-007 los términos de uso tienen su página', () => {
    render(<MemoryRouter><TermsPage /></MemoryRouter>)
    expect(screen.getByRole('heading', { level: 1, name: 'Términos de uso' })).toBeTruthy()
  })
})
