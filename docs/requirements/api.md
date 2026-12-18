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

Una petición que nombra un space que no existe DEBE responder 404.

#### REQ-API-003 — Conflicto

Registrar un usuario con un `email` o un `username` que ya existen, o unirse a un space al que ya pertenece, DEBE responder 409.

#### REQ-API-004 — Validación de la petición

Una petición con un campo ausente o inválido DEBE responder 400 con cada campo inválido en `errors`. Un registro DEBE tener `username` no vacío, `email` no vacío con formato de email y `password` (REQ-AUTH-001); un space DEBE tener `name` y `description` no vacíos.
