import { Link } from 'react-router'
import Contact from '../components/Contact'
import { site } from '../site'
import { usePageTitle } from '../usePageTitle'

export default function TermsPage() {
  usePageTitle('Términos')
  return (
    <article className="legal">
      <h1>Términos de uso</h1>
      <p className="legal-updated">Última actualización: {site.updated}.</p>

      <h2>Qué es Symphony</h2>
      <p>
        Symphony ayuda a músicos a encontrar banda, jam o proyecto. Es una beta gratuita: puede fallar, cambiar o
        borrar datos de prueba, y la ofrecemos tal cual, sin garantías.
      </p>

      <h2>Tu cuenta</h2>
      <p>
        Necesitas al menos 14 años y datos reales para crear una cuenta. Eres responsable de lo que se haga con ella:
        guarda bien tu contraseña.
      </p>

      <h2>Lo que publicas</h2>
      <p>
        Lo que escribes en tu perfil y en tus spaces es tuyo y lo ven otros músicos. Nos permites mostrarlo dentro de
        Symphony mientras siga publicado. No publiques nada ilegal, ofensivo, engañoso ni datos de otras personas sin
        su permiso, ni uses Symphony para enviar spam.
      </p>

      <h2>Quedar con otras personas</h2>
      <p>
        Symphony solo pone en contacto a músicos. Los ensayos, conciertos y acuerdos que hagáis son cosa vuestra:
        queda en sitios seguros y con cabeza.
      </p>

      <h2>Si algo va mal</h2>
      <p>
        Podemos retirar contenido o cerrar cuentas que incumplan estos términos. Tú puedes dejar de usar Symphony y
        pedir que borremos tu cuenta cuando quieras, como explica la <Link to="/privacidad">política de privacidad</Link>.
      </p>

      <h2>Cambios y ley aplicable</h2>
      <p>
        Si cambiamos estos términos, lo diremos aquí con la fecha nueva. Se rigen por la ley española. Para cualquier
        duda, escribe <Contact />.
      </p>
    </article>
  )
}
