import type { ReactNode } from 'react'
import { useSession } from '../session'

/** Pages that need the catalog wait for it and offer a retry if it could not be loaded. */
export default function CatalogGate({ children }: { children: ReactNode }) {
  const { catalog, catalogFailed, retryCatalog } = useSession()
  if (catalog) return <>{children}</>
  if (!catalogFailed) return null
  return (
    <p className="empty" role="alert">
      No se han podido cargar los instrumentos y géneros.{' '}
      <button type="button" className="button-quiet" onClick={retryCatalog}>Reintentar</button>
    </p>
  )
}
