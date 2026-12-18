# Perfiles

Domain: PRF

Scope: Perfil de músico de cada usuario: ciudad, bio, instrumentos con nivel y géneros.

#### REQ-PRF-001 — Editar el perfil propio

`PUT /api/users/me/profile` con `city`, `bio`, `instruments` (cada uno con `instrument` y `level`) y `genres` DEBE sustituir el perfil del usuario del token y responder 200 con el usuario. `bio` DEBE tener como mucho 500 caracteres y `city` como mucho 100. Un mismo instrumento NO DEBE aparecer dos veces; si aparece, la respuesta es la de REQ-API-004 con el campo `instruments`.

#### REQ-PRF-002 — Ver el perfil de otro músico

`GET /api/users/{id}` DEBE devolver el perfil del usuario `{id}` sin su `email`.

## Respuesta de `GET /api/users/me`

`GET /api/users/{id}` devuelve lo mismo sin `email`.

```json
{
  "id": 1,
  "username": "ana",
  "email": "ana@example.com",
  "city": "Madrid",
  "bio": "Bajista de funk y soul",
  "instruments": [{"instrument": "BASS", "level": "ADVANCED"}],
  "genres": ["FUNK", "SOUL"]
}
```
