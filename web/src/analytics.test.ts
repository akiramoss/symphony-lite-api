// @vitest-environment jsdom
import posthog from 'posthog-js'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { startAnalytics, stopAnalytics } from './analytics'

vi.mock('posthog-js', () => ({
  default: { init: vi.fn(), identify: vi.fn(), opt_out_capturing: vi.fn(), reset: vi.fn(), __loaded: false },
}))

afterEach(() => vi.clearAllMocks())

describe('REQ-WEB-009 analítica con PostHog', () => {
  it('REQ-WEB-009 arranca PostHog con páginas vistas, sin grabar sesiones, sin perfiles ni scripts externos', async () => {
    await startAnalytics('symphony-tyvn.onrender.com')
    expect(posthog.init).toHaveBeenCalledTimes(1)
    const [key, options] = vi.mocked(posthog.init).mock.calls[0]
    expect(key).toMatch(/^phc_/)
    expect(options).toMatchObject({
      api_host: 'https://us.i.posthog.com',
      capture_pageview: 'history_change',
      disable_session_recording: true,
      person_profiles: 'identified_only',
      disable_external_dependency_loading: true,
    })
    expect(posthog.identify).not.toHaveBeenCalled()
  })

  it('REQ-WEB-009 en localhost no arranca', async () => {
    await startAnalytics('localhost')
    await startAnalytics('127.0.0.1')
    expect(posthog.init).not.toHaveBeenCalled()
  })

  it('REQ-WEB-008 al parar deja de capturar y borra sus datos', async () => {
    document.cookie = 'ph_phc_test_posthog=1; path=/'
    localStorage.setItem('ph_phc_test_posthog', '1')
    await startAnalytics('symphony-tyvn.onrender.com')
    await stopAnalytics()
    expect(document.cookie).not.toContain('ph_phc_test_posthog')
    expect(localStorage.getItem('ph_phc_test_posthog')).toBeNull()
    expect(posthog.opt_out_capturing).toHaveBeenCalled()
    expect(posthog.reset).toHaveBeenCalled()
  })
})
