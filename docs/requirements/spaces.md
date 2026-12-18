# Spaces

Domain: SPC

Scope: Creación de spaces y pertenencia de los usuarios a ellos.

#### REQ-SPC-001 — Unirse a un space

`POST /api/spaces/{spaceId}/join` DEBE unir al space al usuario del token y responder 200 con el space.
