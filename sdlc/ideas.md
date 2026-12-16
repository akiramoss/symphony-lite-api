# Backlog de ideas

Procedimiento del backlog de ideas y de las notas de reunión. La carpeta de ideas está donde dice PROJECT.md; los commits, el PR y las issues siguen sdlc/workflow.md.

## Ficheros
- La carpeta tiene `unrefined/` (ideas en bruto, sin validar por el equipo) y `refined/` (ideas que el equipo validó, listas para implementar).
- Un fichero por idea, `IDEA-<NNN>-<titulo-kebab>.md`; un tema con varias candidatas es un solo fichero que las lista.
- `<NNN>` tiene 3 dígitos con ceros, es global a las dos carpetas y nunca se reutiliza, tampoco el de una idea borrada. El siguiente es uno más que el mayor entre la salida de `git -P log --all --format=%B --name-only | grep -oE "IDEA-[0-9]{3}" | sort -u | tail -1` y los ficheros IDEA aún sin commit; si no hay ninguno, `001`. Vuelve a comprobarlo tras cada rebase (D17).
- Una idea no lleva campos de estado, responsable ni fecha.
- Sin refinar: `# IDEA-<NNN> — <Título>` y las secciones Idea (1-5 frases), Preguntas abiertas (opcional) y Conflictos (opcional: los IDs DEC, REQ o IDEA que cambiaría). Refinada: lo mismo más Alcance validado (lo que acordó el equipo, con detalle para proponer una implementación) y División propuesta (opcional: commits funcionales).
- Una idea puede citar IDs DEC, REQ e IDEA, pero no justifica una decisión de diseño, y ni los docs del proyecto ni el código citan IDs IDEA (D3). Su Alcance validado es una decisión del equipo: al implementarlo pasa a requisitos, y a un ADR solo si cumple D11.

## Ciclo de vida
Escribe cada cambio en la carpeta (capturar, refinar, descartar) en un PR, sin pedir permiso (A17). El commit cita la issue que nombre el desarrollador o una issue `docs` nueva que creas tú (A8) y que se cierra con F19. Commitea con el scope `ideas` y sigue F13-F15.
1. **Capturar.** Una idea nueva va a `unrefined/` como fichero nuevo, o actualiza la idea que ya trata ese tema.
2. **Refinar.** Cuando el equipo la valide en una reunión, muévela con `git mv` a `refined/`, con el mismo ID, y añade solo el alcance acordado.
3. **Elegir.** Un desarrollador elige una idea refinada; la issue de la tarea cita el ID IDEA en sus referencias (P18) y se le asigna a él (F2); si no existe, créala (A2). Una idea grande puede repartirse en varias issues.
4. **Implementar.** El commit que completa cada issue borra del Alcance validado las líneas que llevó a requisitos y código; el que implementa la última borra el fichero, y en ese commit las ideas que citaban su ID pasan a citar los IDs DEC o REQ que lo sustituyen.
5. **Descartar.** Borra la idea solo cuando el desarrollador diga que el equipo la descartó; git conserva su historia.

## Procesar notas de reunión
1. Clasifica cada punto:
   - **Decisión** (el equipo lo decidió de forma explícita): una regla genérica de proceso, código o docs va a `sdlc/`; un hecho o una regla del proyecto, a PROJECT.md o al doc del proyecto que PROJECT.md indique (el glosario si es un término); una regla de producto que no está implementada ni en un hito planificado, a `refined/` (D1); un ADR solo si cumple D11.
   - **Principio** (un principio de producto estable que el equipo enunció de forma explícita): va a la visión del proyecto.
   - **Pregunta que necesita una iniciativa**: va a esa iniciativa (P10, A9).
   - **Idea**: todo lo que no se decidió de forma explícita, también lo que propones o infieres tú; va a `unrefined/`, como fichero nuevo o actualizando una idea.
   - **Descarte**: sin acción.
2. Contrasta cada Decisión y cada Principio con los ADR, los requisitos y la visión, y cada Idea con las ideas que ya existen; lista cada conflicto con sus IDs. Una idea que una Decisión resuelve se actualiza o se borra en el mismo commit.
3. Pon en el cuerpo del PR una tabla: punto, categoría, fichero destino y conflictos.
4. Si un punto admite dos categorías o tiene un conflicto, para y pregunta antes de escribirlo (A17, A5).
5. Escribe todo en un solo commit de docs, que no se parte aunque cumpla F7.
