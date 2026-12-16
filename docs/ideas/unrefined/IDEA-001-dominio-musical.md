# IDEA-001 — Dominio musical: perfil de músico, tipos de space y plazas abiertas

## Idea
Dar a la API un dominio de músicos. Cada usuario tiene un perfil con instrumentos (cada uno con su nivel), géneros, ciudad, bio y enlaces a su música. Cada space tiene un tipo (banda, jam session o proyecto), géneros, ciudad, un dueño y plazas abiertas (instrumento y nivel que busca). `GET /api/spaces` lista spaces con filtros por género, instrumento buscado y ciudad, paginados.

## Preguntas abiertas
- ¿Qué tipos de space hay y qué distingue a cada uno?
- ¿Los niveles de instrumento son una escala fija (p. ej. principiante, intermedio, avanzado) o libres?
- ¿La ciudad es texto libre o una lista cerrada?
