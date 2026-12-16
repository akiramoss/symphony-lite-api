# IDEA-002 — Unirse a un space por solicitud

## Idea
En vez de unirse directamente, el músico solicita entrar en un space (opcionalmente a una plaza abierta) y el dueño acepta o rechaza. Cada paso se guarda como interacción (`APPLY`, `JOIN`, `LEAVE`), junto a `VIEW` y `LIKE`, que ya existen en `InteractionType` pero no se usan.

## Preguntas abiertas
- ¿Todos los spaces piden solicitud o el dueño puede dejarlo abierto?
- ¿Una solicitud caduca?

## Conflictos
- IDEA-001 (el dueño y las plazas abiertas vienen de allí).
