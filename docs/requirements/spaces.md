# Spaces

Domain: SPC

Scope: Spaces de músicos (bandas, jam sessions y proyectos): creación, plazas abiertas, pertenencia, búsqueda y recomendación.

#### REQ-SPC-001 — Unirse a un space

`POST /api/spaces/{spaceId}/join` DEBE unir al space al usuario del token y responder 200 con el space.

#### REQ-SPC-002 — Crear un space

`POST /api/spaces` con `name`, `description`, `type`, `city`, `genres` y `openPositions` (cada una con `instrument` y `minLevel`) DEBE crear el space con el usuario del token como dueño y como miembro, y responder 200 con el space. `name` DEBE tener entre 1 y 100 caracteres, `description` entre 1 y 1000, `city` como mucho 100, y `type` es obligatorio. La ciudad se guarda sin espacios al principio ni al final.

#### REQ-SPC-003 — Buscar spaces

`GET /api/spaces` DEBE devolver una página de spaces, de más nuevo a más antiguo, filtrada por los parámetros presentes: `type`, `genre`, `instrument` (spaces con una plaza abierta de ese instrumento) y `city` (sin distinguir mayúsculas). `page` empieza en 0 y `size` DEBE estar entre 1 y 50 (por defecto 20).

#### REQ-SPC-004 — Ver un space

`GET /api/spaces/{spaceId}` DEBE devolver el space con su dueño, sus miembros y sus plazas abiertas.

#### REQ-SPC-005 — Gestionar las plazas abiertas

`POST /api/spaces/{spaceId}/positions` con `instrument` y `minLevel` DEBE añadir una plaza abierta, y `DELETE /api/spaces/{spaceId}/positions/{positionId}` DEBE cerrarla; los dos responden 200 con el space. Solo el dueño puede hacerlo (REQ-API-005).

#### REQ-SPC-006 — Salir de un space

`POST /api/spaces/{spaceId}/leave` DEBE sacar del space al usuario del token y responder 200 con el space. El dueño NO DEBE poder salir: si lo intenta, y si lo intenta quien no es miembro, la respuesta es 409 y los miembros no cambian.

#### REQ-SPC-007 — Spaces recomendados

`GET /api/spaces/recommended` DEBE devolver los spaces con una plaza abierta de un instrumento del usuario del token cuyo `minLevel` no supere el nivel del usuario en ese instrumento, excepto aquellos de los que ya es miembro. Los DEBE ordenar por número de géneros en común con el usuario, de más a menos, y a igualdad, de más nuevo a más antiguo.

## Respuesta de un space

El resto de rutas de spaces devuelven un space o una lista de spaces con esta forma:

```json
{
  "id": 7,
  "name": "Funk Lavapiés",
  "description": "Banda de funk; ensayamos los jueves",
  "type": "BAND",
  "city": "Madrid",
  "genres": ["FUNK", "SOUL"],
  "owner": {"id": 1, "username": "ana"},
  "members": [{"id": 1, "username": "ana"}],
  "openPositions": [{"id": 3, "instrument": "DRUMS", "minLevel": "INTERMEDIATE"}],
  "createdAt": "2026-12-18T10:00:00Z"
}
```

Las búsquedas devuelven una página:

```json
{
  "items": [
    {
      "id": 7,
      "name": "Funk Lavapiés",
      "description": "Banda de funk; ensayamos los jueves",
      "type": "BAND",
      "city": "Madrid",
      "genres": ["FUNK"],
      "owner": {"id": 1, "username": "ana"},
      "members": [{"id": 1, "username": "ana"}],
      "openPositions": [{"id": 3, "instrument": "DRUMS", "minLevel": "INTERMEDIATE"}],
      "createdAt": "2026-12-18T10:00:00Z"
    }
  ],
  "page": 0,
  "size": 20,
  "totalItems": 1,
  "totalPages": 1
}
```
