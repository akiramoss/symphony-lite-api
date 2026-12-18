# Analytics

Domain: ANA

Scope: Rankings de spaces calculados a partir de las interacciones.

#### REQ-ANA-001 — Spaces top

`GET /api/spaces/top` DEBE devolver los spaces con al menos una interacción JOIN, ordenados de más a menos interacciones JOIN.

#### REQ-ANA-002 — Spaces en tendencia

`GET /api/spaces/trending?hours=N` DEBE devolver los spaces con al menos una interacción JOIN en las últimas N horas, ordenados de más a menos de esas interacciones. NO DEBE contar las interacciones JOIN anteriores a esas N horas. `hours` DEBE ser un entero entre 1 y 720; si falta o queda fuera de ese rango, la respuesta es la de REQ-API-004.

## Respuesta

`GET /api/spaces/top` y `GET /api/spaces/trending` devuelven un array JSON de spaces, en el orden de su requisito:

```json
[
  {"id": 7, "name": "Jazz Trio Lavapiés", "description": "Ensayos los jueves"},
  {"id": 3, "name": "Rock Torrelodones", "description": "Buscamos batería"}
]
```
