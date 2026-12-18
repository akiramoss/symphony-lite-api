import { useEffect, useRef } from 'react'

const BARS = 18
const ACTIVE_MS = 2500
const RESTING = 0.35

/**
 * Decorative equalizer in the header. It plays while the pointer moves, with the bars rising where the
 * pointer is, and settles a few seconds after it stops. With reduced motion it stays still.
 */
export default function Equalizer() {
  const container = useRef<HTMLDivElement>(null)

  useEffect(() => {
    const element = container.current
    if (!element) return

    const motion = window.matchMedia('(prefers-reduced-motion: reduce)')
    const bars = Array.from(element.children) as HTMLElement[]
    let box = element.getBoundingClientRect()
    let pointerX: number | null = null
    let lastMove = -Infinity
    let frame = 0

    const rest = () => bars.forEach((bar) => { bar.style.transform = `scaleY(${RESTING})` })

    const draw = (time: number) => {
      if (time - lastMove > ACTIVE_MS) {
        rest()
        frame = 0
        return
      }
      bars.forEach((bar, index) => {
        const idle = 0.3 + 0.22 * Math.sin(time / 420 + index * 0.9) + 0.12 * Math.sin(time / 190 + index * 2.3)
        let boost = 0
        if (pointerX !== null) {
          const center = box.left + ((index + 0.5) / BARS) * box.width
          boost = Math.max(0, 0.65 - (Math.abs(pointerX - center) / box.width) * 1.6)
        }
        bar.style.transform = `scaleY(${Math.min(1, idle + boost).toFixed(3)})`
      })
      frame = requestAnimationFrame(draw)
    }

    const onMove = (event: PointerEvent) => {
      if (motion.matches) return
      box = element.getBoundingClientRect()
      pointerX = event.clientX
      lastMove = performance.now()
      if (!frame) frame = requestAnimationFrame(draw)
    }
    const onOut = (event: PointerEvent) => {
      if (event.relatedTarget === null) pointerX = null
    }
    const onMotionChange = () => {
      if (!motion.matches) return
      cancelAnimationFrame(frame)
      frame = 0
      rest()
    }

    rest()
    window.addEventListener('pointermove', onMove)
    document.documentElement.addEventListener('pointerout', onOut)
    motion.addEventListener('change', onMotionChange)
    return () => {
      cancelAnimationFrame(frame)
      window.removeEventListener('pointermove', onMove)
      document.documentElement.removeEventListener('pointerout', onOut)
      motion.removeEventListener('change', onMotionChange)
    }
  }, [])

  return (
    <div className="equalizer" ref={container} aria-hidden="true">
      {Array.from({ length: BARS }, (_, index) => <span key={index} />)}
    </div>
  )
}
