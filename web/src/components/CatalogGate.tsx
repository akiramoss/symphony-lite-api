import type { ReactNode } from 'react'
import { useSession } from '../session'
import { usePageTitle } from '../usePageTitle'

/**
 * Pages that need the catalog wait for it and offer a retry if it could not be loaded.
 * A whole page passes its title so the tab shows it while waiting; a part of a page passes none.
 */
export default function CatalogGate({ title = null, children }: { title?: string | null; children: ReactNode }) {
  const { catalog, catalogFailed, retryCatalog } = useSession()
  usePageTitle(title)
  if (catalog) return <>{children}</>
  if (!catalogFailed) return null
  return (
    <p className="empty" role="alert">
      No se han podido cargar los instrumentos y géneros.{' '}
      <button type="button" className="button-quiet" onClick={retryCatalog}>Reintentar</button>
    </p>
  )
}
