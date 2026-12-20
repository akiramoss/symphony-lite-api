import type { PostHog } from 'posthog-js'
import { storedConsent } from './consent'
import { site } from './site'

const LOCAL_HOSTS = ['localhost', '127.0.0.1', '[::1]']

let client: PostHog | null = null

/**
 * Starts PostHog (REQ-WEB-009). Only called after the person accepts the analytics (REQ-WEB-008); the library
 * is a separate chunk, so whoever does not accept never downloads it.
 */
export async function startAnalytics(hostname: string = window.location.hostname): Promise<void> {
  if (client || LOCAL_HOSTS.includes(hostname)) return
  const { default: posthog } = await import('posthog-js')
  // The person may have changed their mind while the library was downloading.
  if (client || storedConsent() !== 'granted') return
  posthog.init(site.posthogKey, {
    api_host: site.posthogHost,
    capture_pageview: 'history_change',
    capture_pageleave: true,
    autocapture: false,
    person_profiles: 'identified_only',
    disable_session_recording: true,
    disable_surveys: true,
    disable_web_experiments: true,
    disable_external_dependency_loading: true,
    advanced_disable_flags: true,
  })
  client = posthog
}

/**
 * Stops PostHog and deletes what it kept in the browser. A running PostHog keeps listeners in the page and
 * reads its opt-out mark from the browser, so that mark stays and the page is reloaded: the new page, with the
 * consent denied, never loads PostHog and deletes the mark too.
 */
export async function stopAnalytics(reload: () => void = () => window.location.reload()): Promise<void> {
  if (!client) {
    clearPostHogData(window.location.hostname, false)
    return
  }
  client.opt_out_capturing()
  client = null
  clearPostHogData(window.location.hostname, true)
  reload()
}

/** Deletes PostHog's cookies, also those set for the parent domains, and its local and session storage. */
export function clearPostHogData(hostname: string, keepOptOut: boolean) {
  const isPostHog = (name: string) =>
    name.startsWith('ph_') || (name.startsWith('__ph_') && !(keepOptOut && name.startsWith('__ph_opt_in_out')))
  const parts = hostname.split('.')
  const domains = [''].concat(parts.slice(0, -1).map((_, i) => `; domain=.${parts.slice(i).join('.')}`))
  document.cookie.split(';')
    .map((cookie) => cookie.split('=')[0].trim())
    .filter(isPostHog)
    .forEach((name) => domains.forEach((domain) => {
      document.cookie = `${name}=; Max-Age=0; path=/${domain}`
    }))
  for (const storage of [localStorage, sessionStorage]) {
    Object.keys(storage).filter(isPostHog).forEach((key) => storage.removeItem(key))
  }
}
