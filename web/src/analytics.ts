import type { PostHog } from 'posthog-js'
import { site } from './site'

const LOCAL_HOSTS = ['localhost', '127.0.0.1', '[::1]']

let client: PostHog | null = null

/**
 * Starts PostHog (REQ-WEB-009). Only called after the person accepts the analytics (REQ-WEB-008); the library
 * is a separate chunk, so whoever does not accept never downloads it.
 */
export async function startAnalytics(hostname: string = window.location.hostname): Promise<void> {
  if (LOCAL_HOSTS.includes(hostname)) return
  const { default: posthog } = await import('posthog-js')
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

/** Stops PostHog if it runs and deletes what it kept in the browser. */
export async function stopAnalytics(): Promise<void> {
  if (client) {
    client.opt_out_capturing()
    client.reset()
    client = null
  }
  document.cookie.split(';')
    .map((cookie) => cookie.split('=')[0].trim())
    .filter((name) => name.startsWith('ph_'))
    .forEach((name) => { document.cookie = `${name}=; Max-Age=0; path=/` })
  Object.keys(localStorage).filter((key) => key.startsWith('ph_')).forEach((key) => localStorage.removeItem(key))
}
