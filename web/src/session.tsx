import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react'
import { api, setUnauthorizedHandler, storeToken, storedToken, type AuthResponse, type Catalog, type User } from './api'

interface Session {
  user: User | null
  catalog: Catalog | null
  catalogFailed: boolean
  retryCatalog: () => void
  ready: boolean
  signIn: (auth: AuthResponse) => void
  signOut: () => void
  setUser: (user: User) => void
}

const SessionContext = createContext<Session | null>(null)

export function SessionProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null)
  const [catalog, setCatalog] = useState<Catalog | null>(null)
  const [catalogFailed, setCatalogFailed] = useState(false)
  const [ready, setReady] = useState(false)

  const retryCatalog = useCallback(() => {
    setCatalogFailed(false)
    api.catalog().then(setCatalog).catch(() => setCatalogFailed(true))
  }, [])

  const signOut = useCallback(() => {
    storeToken(null)
    setUser(null)
  }, [])

  useEffect(() => {
    setUnauthorizedHandler(signOut)
    retryCatalog()
    if (!storedToken()) {
      setReady(true)
      return
    }
    // A 401 signs out through the unauthorized handler; any other failure keeps the token for the next try.
    api.me()
      .then(setUser)
      .catch(() => {})
      .finally(() => setReady(true))
  }, [signOut, retryCatalog])

  const value = useMemo<Session>(() => ({
    user,
    catalog,
    catalogFailed,
    retryCatalog,
    ready,
    signIn: (auth) => {
      storeToken(auth.token)
      setUser(auth.user)
    },
    signOut,
    setUser,
  }), [user, catalog, catalogFailed, retryCatalog, ready, signOut])

  return <SessionContext.Provider value={value}>{children}</SessionContext.Provider>
}

export function useSession(): Session {
  const session = useContext(SessionContext)
  if (!session) throw new Error('useSession outside SessionProvider')
  return session
}
