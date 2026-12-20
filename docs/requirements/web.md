# Web

Domain: WEB

Scope: Cómo se presenta la web de Symphony en el navegador, fuera del contenido de cada página.

#### REQ-WEB-001 — Icono de Symphony

La web DEBE servir su icono en `/favicon.svg` (`image/svg+xml`), `/favicon-32.png` (`image/png`, 32×32) y `/apple-touch-icon.png` (`image/png`, 180×180), tanto a través de nginx como desde la API sola, y `index.html` DEBE enlazarlos para que el navegador los muestre en la pestaña, en los marcadores y en la pantalla de inicio del móvil.

#### REQ-WEB-002 — Título de la pestaña

Cada página DEBE poner como título de la pestaña «<página> · Symphony». En la ficha de un space, `<página>` DEBE ser el nombre del space, y en la de un músico, su nombre de usuario, en cuanto se cargan; mientras cargan o si no existen, el nombre de la sección. Una página que espera al catálogo de instrumentos y géneros DEBE tener ya su título mientras espera. La página de inicio (Explorar) DEBE titularse solo «Symphony».

#### REQ-WEB-003 — robots.txt

`GET /robots.txt` DEBE responder `text/plain` y permitir a los buscadores la portada y las fichas de los spaces, y DEBE ocultarles `/api/`, `/perfil`, `/nuevo`, `/para-ti` y `/musicos/`, que piden sesión. DEBE terminar con la línea `Sitemap:` con la URL absoluta de REQ-WEB-004, en el mismo esquema y dominio de la petición.

#### REQ-WEB-004 — Sitemap

`GET /sitemap.xml` DEBE responder un sitemap XML válido (`application/xml`) con la URL absoluta de la portada y la de cada space (`/spaces/{id}`), esta última con `lastmod` igual al día de creación del space.

#### REQ-WEB-005 — Tarjeta al compartir

`index.html` DEBE llevar `meta name="description"`, `og:title`, `og:description`, `og:type`, `og:image` con una URL absoluta a `/og-image.png` (PNG de 1200×630) y `twitter:card` a `summary_large_image`. Cuando la API sirve `/spaces/{id}` de un space que existe, DEBE devolver esa misma página con el título «<nombre> · Symphony» en `title` y `og:title`, la descripción del space en `description` y `og:description` (recortada a 200 caracteres y terminada en «…» si es más larga) y la URL de la ficha en `og:url`, con los caracteres especiales de HTML escapados. nginx DEBE pasar esas fichas a la API.

#### REQ-WEB-006 — Caché y compresión

Los ficheros de `/assets/`, cuyos nombres llevan un hash del contenido, DEBEN servirse con `Cache-Control` público de un año, y las respuestas de texto (HTML, CSS, JavaScript, JSON, SVG) DEBEN poder llegar comprimidas, tanto desde la API como desde nginx. `index.html` NO DEBE guardarse en caché sin revalidar.

#### REQ-WEB-007 — Privacidad y términos

La web DEBE tener una página `/privacidad`, con quién trata los datos y cómo contactar, qué datos guarda Symphony y para qué, dónde se alojan, con qué proveedores se comparten (Render, PostHog), cuánto tiempo se guardan y cómo ejercer los derechos de acceso, rectificación, supresión y reclamación, y una página `/terminos` con las condiciones de uso de la beta. El pie de todas las páginas DEBE enlazar las dos, y el formulario de registro DEBE enlazarlas antes del botón.

#### REQ-WEB-008 — Consentimiento de cookies

Mientras la persona no haya decidido, la web DEBE mostrar un aviso con «Aceptar» y «Rechazar» igual de visibles. Sin aceptar, la web NO DEBE cargar la analítica ni guardar cookies o datos de analítica. La decisión DEBE guardarse en el navegador y poder cambiarse desde «Preferencias de cookies» en el pie; al rechazar después de haber aceptado, la web DEBE parar la analítica y borrar sus datos del navegador.

#### REQ-WEB-009 — Analítica con PostHog

Con consentimiento, la web DEBE enviar a PostHog las páginas vistas, sin identificar a la persona (ni email, ni nombre de usuario, ni id), sin grabar sesiones y sin cargar scripts de fuera de Symphony. La política de contenido de REQ-API-008 DEBE permitir solo la conexión a `https://us.i.posthog.com` como origen externo. En `localhost` la analítica NO DEBE arrancar.

#### REQ-WEB-010 — Página no encontrada

Una ruta de la web que no existe DEBE mostrar un título «Esta página no existe», una frase que explique qué hacer y un botón a Explorar, y DEBE marcarse `noindex` para que los buscadores no la guarden.

#### REQ-WEB-011 — Botón principal de la portada

La portada DEBE mostrar a quien no tiene sesión un botón «Crea tu cuenta» que lleva al registro, como acción principal, y NO DEBE mostrarlo a quien ya la tiene.
