import { useEffect } from 'react'

// Puts "<page> · Symphony" in the browser tab (REQ-WEB-002); without a page, just "Symphony".
export function usePageTitle(page?: string) {
  useEffect(() => {
    document.title = page ? `${page} · Symphony` : 'Symphony'
  }, [page])
}
