import { useState, type FormEvent } from 'react'
import { Link, Navigate, useNavigate } from 'react-router'
import { api, ApiError } from '../api'
import Field from '../components/Field'
import { useSession } from '../session'
import { usePageTitle } from '../usePageTitle'

export default function AuthPage({ mode }: { mode: 'login' | 'register' }) {
  const { user, signIn } = useSession()
  const navigate = useNavigate()
  const [username, setUsername] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [website, setWebsite] = useState('')
  const [error, setError] = useState<ApiError | null>(null)
  const [sending, setSending] = useState(false)
  const registering = mode === 'register'
  usePageTitle(registering ? 'Crear cuenta' : 'Entrar')

  if (user) return <Navigate to="/" replace />

  const submit = async (event: FormEvent) => {
    event.preventDefault()
    setSending(true)
    setError(null)
    try {
      const auth = registering ? await api.register(username, email, password, website) : await api.login(email, password)
      signIn(auth)
      navigate(registering ? '/perfil' : '/')
    } catch (failure) {
      setError(failure instanceof ApiError ? failure : new ApiError(0, 'No hay conexión con Symphony.', []))
    } finally {
      setSending(false)
    }
  }

  return (
    <section className="narrow">
      <h1>{registering ? 'Crea tu cuenta' : 'Entra en Symphony'}</h1>
      <p className="lede">
        {registering
          ? 'Después podrás decir qué tocas y encontrar spaces que buscan tu instrumento.'
          : 'Con tu email y tu contraseña.'}
      </p>
      <form onSubmit={submit} className="form" noValidate>
        {registering && (
          <Field label="Nombre de usuario" error={error?.fieldMessage('username')}>
            <input
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              autoComplete="username"
              minLength={2}
              maxLength={40}
              required
            />
          </Field>
        )}
        <Field label="Email" error={error?.fieldMessage('email')}>
          <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} autoComplete="email" maxLength={254} required />
        </Field>
        <Field
          label="Contraseña"
          error={error?.fieldMessage('password')}
          hint={registering ? 'Al menos 8 caracteres.' : undefined}
        >
          <input
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            autoComplete={registering ? 'new-password' : 'current-password'}
            required
          />
        </Field>
        {registering && (
          // Field for bots (REQ-AUTH-006): hidden from people and from screen readers, never focused.
          <div className="trap" aria-hidden="true">
            <label>
              Tu web
              <input value={website} onChange={(e) => setWebsite(e.target.value)} tabIndex={-1} autoComplete="off" />
            </label>
          </div>
        )}
        {error && error.needsGeneralMessage(registering ? ['username', 'email', 'password'] : ['email', 'password']) && (
          <p className="form-error" role="alert">{error.message}</p>
        )}
        {registering && (
          <p className="form-note">
            Al crear tu cuenta aceptas los <Link to="/terminos">términos de uso</Link> y la{' '}
            <Link to="/privacidad">política de privacidad</Link>.
          </p>
        )}
        <button type="submit" className="button" disabled={sending}>
          {registering ? 'Crear cuenta' : 'Entrar'}
        </button>
      </form>
      <p className="switch">
        {registering ? <>¿Ya tienes cuenta? <Link to="/entrar">Entra</Link></> : <>¿Primera vez? <Link to="/registro">Crea una cuenta</Link></>}
      </p>
    </section>
  )
}
