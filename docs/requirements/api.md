# API

Domain: API

Scope: Contrato común de la API HTTP: formato de los errores y validación de las peticiones.

#### REQ-API-001 — Formato de error

Toda respuesta de error DEBE ser un objeto JSON con `success` a `false`, `message` con la causa, `timestamp` con el instante del error en UTC (ISO 8601) y `errors` con un elemento `{field, message}` por cada campo inválido, vacío si no hay ninguno.

```json
{
  "success": false,
  "message": "Invalid request",
  "timestamp": "2026-12-16T22:45:00Z",
  "errors": [{"field": "name", "message": "must not be blank"}]
}
```

#### REQ-API-002 — Recurso inexistente

Una petición que nombra un space, un usuario o una plaza que no existen DEBE responder 404.

#### REQ-API-003 — Conflicto

Registrar un usuario con un `email` o un `username` que ya existen, o unirse a un space al que ya pertenece, DEBE responder 409.

#### REQ-API-004 — Validación de la petición

Una petición con un campo ausente o inválido DEBE responder 400 con cada campo inválido en `errors`. Los campos y sus límites los fija el requisito de cada petición, por ejemplo REQ-AUTH-001, REQ-PRF-001 y REQ-SPC-002; un registro DEBE tener además `username` no vacío y `email` no vacío con formato de email.

#### REQ-API-005 — Acción reservada al dueño

Una petición que cambia un space y que solo puede hacer su dueño DEBE responder 403 si la hace otro usuario, sin cambiar nada.

#### REQ-API-006 — Catálogo

`GET /api/catalog` DEBE devolver, sin pedir token, los valores admitidos de `instruments`, `levels` (de menor a mayor), `genres` y `spaceTypes`.

#### REQ-API-007 — La API sirve la web

Una petición `GET` a una ruta fuera de `/api` DEBE devolver el fichero de la web con esa ruta si existe y, si no, su `index.html`, para que la web resuelva la ruta. Una ruta de `/api` que no existe NO DEBE devolver la web, sino el error 404 de REQ-API-002.

#### REQ-API-008 — Cabeceras de seguridad

Toda respuesta, de la API y de la web, servida por la API o por nginx, DEBE llevar `Content-Security-Policy` que solo permita cargar scripts, estilos, fuentes, imágenes y conexiones del propio origen (más los que añada un requisito) y prohíba incrustar la web en otra (`frame-ancestors 'none'`), `Referrer-Policy: strict-origin-when-cross-origin`, `Permissions-Policy` que desactive cámara, micrófono y geolocalización, `X-Content-Type-Options: nosniff` y `X-Frame-Options: DENY`.
