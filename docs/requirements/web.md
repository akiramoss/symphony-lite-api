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
