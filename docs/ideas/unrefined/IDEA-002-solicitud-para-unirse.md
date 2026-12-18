# IDEA-002 — Unirse a un space por solicitud

## Idea
En vez de unirse directamente, el músico solicita entrar en un space (opcionalmente a una plaza abierta) y el dueño acepta o rechaza. Cada paso se guarda como interacción (`APPLY`, además de `JOIN` y `LEAVE`).

## Preguntas abiertas
- ¿Todos los spaces piden solicitud o el dueño puede dejarlo abierto?
- ¿Una solicitud caduca?

## Conflictos
- REQ-SPC-001 (unirse pasaría a ser una solicitud que acepta el dueño de REQ-SPC-002).
