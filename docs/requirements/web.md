# Web

Domain: WEB

Scope: Cómo se presenta la web de Symphony en el navegador, fuera del contenido de cada página.

#### REQ-WEB-001 — Icono de Symphony

La web DEBE servir su icono en `/favicon.svg` (`image/svg+xml`), `/favicon-32.png` (`image/png`, 32×32) y `/apple-touch-icon.png` (`image/png`, 180×180), tanto a través de nginx como desde la API sola, y `index.html` DEBE enlazarlos para que el navegador los muestre en la pestaña, en los marcadores y en la pantalla de inicio del móvil.

#### REQ-WEB-002 — Título de la pestaña

Cada página DEBE poner como título de la pestaña «<página> · Symphony». En la ficha de un space, `<página>` DEBE ser el nombre del space, y en la de un músico, su nombre de usuario, en cuanto se cargan; mientras cargan o si no existen, el nombre de la sección. Una página que espera al catálogo de instrumentos y géneros DEBE tener ya su título mientras espera. La página de inicio (Explorar) DEBE titularse solo «Symphony».
