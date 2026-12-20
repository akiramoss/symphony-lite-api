export type Consent = 'granted' | 'denied'

const KEY = 'symphony.consent'

export function storedConsent(): Consent | null {
  try {
    const value = localStorage.getItem(KEY)
    return value === 'granted' || value === 'denied' ? value : null
  } catch {
    return null
  }
}

export function storeConsent(consent: Consent) {
  try {
    localStorage.setItem(KEY, consent)
  } catch {
    // Without storage the choice lasts until the page is closed.
  }
}
