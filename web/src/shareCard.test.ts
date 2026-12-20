import { readFileSync } from 'node:fs'
import { describe, expect, it } from 'vitest'

const html = readFileSync(new URL('../index.html', import.meta.url), 'utf8')

function meta(attribute: 'name' | 'property', key: string): string | undefined {
  const tag = html.match(new RegExp(`<meta ${attribute}="${key}" content="([^"]*)"`))
  return tag?.[1]
}

describe('REQ-WEB-005 tarjeta al compartir', () => {
  it('REQ-WEB-005 index.html lleva descripción, Open Graph y tarjeta grande de Twitter', () => {
    expect(meta('name', 'description')).toBeTruthy()
    expect(meta('property', 'og:title')).toBe('Symphony')
    expect(meta('property', 'og:description')).toBeTruthy()
    expect(meta('property', 'og:type')).toBe('website')
    expect(meta('property', 'og:image')).toMatch(/^https:\/\/[^/]+\/og-image\.png$/)
    expect(meta('name', 'twitter:card')).toBe('summary_large_image')
  })

  it('REQ-WEB-005 la imagen para compartir es un PNG de 1200×630', () => {
    const png = readFileSync(new URL('../public/og-image.png', import.meta.url))
    expect(png.subarray(1, 4).toString('ascii')).toBe('PNG')
    expect(png.readUInt32BE(16)).toBe(1200)
    expect(png.readUInt32BE(20)).toBe(630)
  })
})
