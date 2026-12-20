// @vitest-environment jsdom
// @vitest-environment-options {"url": "https://symphony-tyvn.onrender.com/"}
import posthog from 'posthog-js'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { startAnalytics, stopAnalytics } from './analytics'

// The real library, without network: every request it makes is answered empty.
beforeEach(() => {
  vi.stubGlobal('fetch', vi.fn(async () => new Response('{}', { status: 200 })))
  Object.defineProperty(navigator, 'sendBeacon', { value: vi.fn(() => true), configurable: true })
  localStorage.setItem('symphony.consent', 'granted')
})

afterEach(() => {
  vi.unstubAllGlobals()
  localStorage.clear()
  sessionStorage.clear()
})

function posthogTraces(): string[] {
  const cookies = document.cookie.split(';').map((cookie) => cookie.trim().split('=')[0]).filter(Boolean)
  return [...cookies, ...Object.keys(localStorage), ...Object.keys(sessionStorage)]
    .filter((name) => name.startsWith('ph_') || name.startsWith('__ph_'))
}

describe('REQ-WEB-009 analítica con PostHog', () => {
  it('REQ-WEB-009 en localhost no arranca', async () => {
    const init = vi.spyOn(posthog, 'init')
    await startAnalytics('localhost')
    await startAnalytics('127.0.0.1')
    expect(init).not.toHaveBeenCalled()
    init.mockRestore()
  })

  it('REQ-WEB-009 no arranca si el consentimiento se retiró mientras se descargaba', async () => {
    const init = vi.spyOn(posthog, 'init')
    localStorage.setItem('symphony.consent', 'denied')
    await startAnalytics()
    expect(init).not.toHaveBeenCalled()
    init.mockRestore()
  })

  it('REQ-WEB-009 arranca PostHog con páginas vistas, sin grabar sesiones, sin perfiles ni scripts externos', async () => {
    const init = vi.spyOn(posthog, 'init')
    const identify = vi.spyOn(posthog, 'identify')
    await startAnalytics()
    const [key, options] = init.mock.calls[0]
    expect(key).toMatch(/^phc_/)
    expect(options).toMatchObject({
      api_host: 'https://us.i.posthog.com',
      capture_pageview: 'history_change',
      autocapture: false,
      disable_session_recording: true,
      person_profiles: 'identified_only',
      disable_external_dependency_loading: true,
    })
    expect(posthog.is_capturing()).toBe(true)
    expect(identify).not.toHaveBeenCalled()

    // REQ-WEB-008: rejecting afterwards stops the capture, deletes its traces and reloads the page.
    expect(posthogTraces().length).toBeGreaterThan(0)
    const reload = vi.fn()
    await stopAnalytics(reload)
    expect(posthog.is_capturing()).toBe(false)
    expect(reload).toHaveBeenCalledTimes(1)
    expect(posthogTraces().every((name) => name.startsWith('__ph_opt_in_out'))).toBe(true)

    // After the reload PostHog is not loaded and the opt-out mark goes too.
    await stopAnalytics(reload)
    expect(posthogTraces()).toEqual([])
    expect(reload).toHaveBeenCalledTimes(1)
  })

  it('REQ-WEB-008 rechazar sin haber aceptado no recarga la página', async () => {
    const reload = vi.fn()
    await stopAnalytics(reload)
    expect(reload).not.toHaveBeenCalled()
  })
})
