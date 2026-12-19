import { useEffect } from 'react'

// Puts "<page> · Symphony" in the browser tab; without a page, just "Symphony". null leaves the tab as it is.
export function usePageTitle(page?: string | null) {
  useEffect(() => {
    if (page === null) return
    document.title = page ? `${page} · Symphony` : 'Symphony'
  }, [page])
}
