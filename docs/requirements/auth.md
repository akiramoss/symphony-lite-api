# Auth

Domain: AUTH

Scope: Registro, inicio de sesión e identificación de los usuarios en la API.

#### REQ-AUTH-001 — Registro

`POST /api/auth/register` con `username`, `email` y `password` DEBE crear el usuario y responder 201 con un token. `password` DEBE tener al menos 8 caracteres y como mucho 72 bytes en UTF-8. La respuesta NO DEBE incluir la contraseña.

#### REQ-AUTH-002 — Inicio de sesión

`POST /api/auth/login` con `email` y `password` correctos DEBE responder 200 con un token. Con un email desconocido o una contraseña incorrecta DEBE responder 401 con el mismo mensaje en los dos casos.

#### REQ-AUTH-003 — Identificación por token

Las peticiones que no cubre REQ-AUTH-004 DEBEN llevar `Authorization: Bearer <token>`; sin token, con un token inválido o con uno caducado DEBEN responder 401. El servidor DEBE identificar al usuario por el token: `GET /api/users/me` devuelve el usuario del token.

#### REQ-AUTH-004 — Rutas públicas

El registro, el inicio de sesión, `GET /api/health`, `GET /api/catalog`, las peticiones `GET` bajo `/api/spaces`, salvo `GET /api/spaces/recommended`, y las rutas fuera de `/api` (la web, REQ-API-007) NO DEBEN pedir token, y DEBEN responder igual aunque llegue un token inválido o caducado.

## Respuesta del registro y del inicio de sesión

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxIn0.c2lnbmF0dXJl",
  "tokenType": "Bearer",
  "expiresAt": "2026-12-19T10:00:00Z",
  "user": {"id": 1, "username": "ana", "email": "ana@example.com", "city": null, "bio": null, "instruments": [], "genres": []}
}
```
