import { Link } from 'react-router'
import Contact from '../components/Contact'
import { site } from '../site'
import { usePageTitle } from '../usePageTitle'

export default function PrivacyPage() {
  usePageTitle('Privacidad')
  return (
    <article className="legal">
      <h1>Política de privacidad</h1>
      <p className="legal-updated">Última actualización: {site.updated}.</p>

      <h2>Quién trata tus datos</h2>
      <p>
        Symphony es un proyecto en beta de {site.owner}, responsable del tratamiento de tus datos. Para cualquier
        duda sobre ellos puedes escribir <Contact />.
      </p>

      <h2>Qué datos guardamos y para qué</h2>
      <ul>
        <li><strong>Tu cuenta:</strong> nombre de usuario, email y contraseña cifrada (nunca la guardamos en claro), para que puedas entrar.</li>
        <li><strong>Tu perfil:</strong> ciudad, biografía, instrumentos con su nivel y géneros, si los rellenas. Los ven los demás músicos, salvo tu email.</li>
        <li><strong>Tus spaces:</strong> los que creas y a los que te unes, con sus plazas. Son públicos para que otros músicos los encuentren.</li>
        <li><strong>Tu actividad en Symphony:</strong> qué spaces ves, creas o a cuáles te unes, para recomendarte plazas y mostrar las tendencias.</li>
        <li><strong>Datos técnicos:</strong> tu IP y tu navegador quedan en los registros del servidor, y los intentos fallidos de inicio de sesión se cuentan unos minutos para frenar ataques.</li>
        <li><strong>Analítica, solo si la aceptas:</strong> qué páginas visitas, sin tu nombre ni tu email (ver «Cookies»).</li>
      </ul>
      <p>
        La base legal es el contrato que aceptas al crear tu cuenta para los cuatro primeros puntos, nuestro interés
        legítimo en mantener el servicio seguro para los datos técnicos, y tu consentimiento para la analítica.
      </p>

      <h2>Dónde están y con quién se comparten</h2>
      <p>
        No vendemos tus datos ni los usamos para publicidad. Solo los tratan dos proveedores que trabajan para nosotros:
        Render, que aloja la web, la API y la base de datos en Estados Unidos, y PostHog, que recibe la analítica si
        la aceptas, también en Estados Unidos. Las transferencias fuera de la Unión Europea se amparan en las
        cláusulas contractuales tipo de la Comisión Europea que ofrecen esos proveedores.
      </p>

      <h2>Cookies</h2>
      <p>
        Para mantener tu sesión, el navegador guarda un token en su almacenamiento local; es imprescindible para usar
        tu cuenta y no necesita permiso. Si aceptas la analítica, PostHog guarda además una cookie propia para contar
        visitas; si la rechazas, no se carga. Puedes cambiar tu decisión cuando quieras en «Preferencias de cookies»,
        al pie de cada página.
      </p>

      <h2>Cuánto tiempo</h2>
      <p>
        Tus datos se guardan mientras tengas cuenta. Si pides borrarla, eliminamos tu cuenta, tu perfil y tu actividad
        en un máximo de 30 días. Los datos de analítica se conservan como mucho un año.
      </p>

      <h2>Tus derechos</h2>
      <p>
        Puedes pedir acceso a tus datos, su rectificación, su supresión o su portabilidad, oponerte a su tratamiento o
        limitarlo, escribiendo <Contact />. Tu perfil lo puedes corregir tú mismo desde <Link to="/perfil">tu perfil</Link>.
        Si crees que no hemos atendido bien tu petición, puedes reclamar ante la Agencia Española de Protección de
        Datos (aepd.es).
      </p>

      <h2>Edad</h2>
      <p>Para crear una cuenta tienes que tener al menos 14 años.</p>

      <h2>Contacto</h2>
      <p>Para cualquier pregunta sobre esta política, escribe <Contact />.</p>
    </article>
  )
}
