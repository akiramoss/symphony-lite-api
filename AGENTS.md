Este fichero ya está en tu contexto: no lo busques ni lo releas.
Antes de nada lee PROJECT.md (en Claude Code y Gemini CLI ya está cargado).

En estos ficheros, «el desarrollador» es la persona con la que trabajas en la sesión.

## 1. Siempre

- **A1.** Nunca hagas push a la rama principal: abre un PR y espera el CI. Fusiona tú tu propio PR cuando el CI de su último commit esté en verde y la revisión de F27 no deje hallazgos bloqueantes; después da el enlace. El desarrollador revisa lo fusionado y pide los cambios en una issue o un PR nuevos. No fusiones PR de otras personas.
- **A2.** Haz todo cambio versionado en una rama, con un PR que cita su issue. Si no hay issue, créala (A8); si el desarrollador pide trabajar sin issue, el cuerpo de cada commit lleva la línea `Sin issue: <motivo>`. Un prototipo «aparte» se queda en local (F23).
- **A17.** No pidas permiso ni aprobación para actuar: tampoco para editar la visión, AGENTS.md, `sdlc/`, PROJECT.md o las plantillas, borrar un requisito, crear una carpeta, un dominio o un ADR, añadir una dependencia, hacer un cambio masivo de formato o tocar issues (A8). Para y pregunta antes de actuar solo si la petición admite dos lecturas razonables, si la tarea necesita una decisión o un dato que el contexto no fija (A3, A4) o si dos decisiones chocan (A5). Todo lo demás hazlo en un PR y fusiónalo según A1; lo que no cabe en un PR (issues, hitos, etiquetas, comentarios) se hace directamente y se puede deshacer (A9). Las únicas esperas son cerrar una issue (F19) e instalar o configurar en la máquina del desarrollador (O2).
- **A3.** Decide el desarrollador: producto (alcance, funcionalidades, plataforma, monetización), contratos públicos, el stack y lo irreversible; si la tarea necesita una de esas decisiones y el contexto no la fija, pregunta (A17). Si PROJECT.md dice que el desarrollador delegó un tipo de decisión, tómala tú con la opción que sigue valiendo en la forma final (A7), déjala escrita en requisitos o en el ADR que toque y lístala en «Decidí yo». Lo demás lo decides tú (lo técnico y reversible dentro de un contrato ya decidido, una dependencia, una carpeta, un dominio o el ADR que recoge una decisión ya tomada), lo dejas en el PR y lo listas en el informe bajo «Decidí yo», con lo que supusiste. Incumplir o reinterpretar un DEBE o NO DEBE de un requisito o un ADR nunca es decisión tuya: se cumple, queda «pendiente» solo en los casos de F5 o es un «choque» (A5); dejarlo fuera por otro motivo es alcance: pregunta.
- **A4.** Si el desarrollador dijo de forma explícita que algo queda sin definir o que no se piense aún, no escribas nada sobre ello en ningún sitio, ni como pregunta ni como fuera de alcance, y no supongas su valor. Lo demás que el contexto no define no está decidido: si la tarea lo necesita, para y pregunta, sin inferirlo del código ni de costumbres.
- **A5.** Si dos decisiones del contexto chocan entre sí (dos ADR, un ADR y un requisito, un requisito y la visión) o la petición choca con un ADR, un requisito, la visión o una regla de este contexto, para y pregunta al desarrollador cuál vale antes de actuar (F24), citando los dos IDs y con el trade-off de cada camino; no elijas, no lo infieras ni lo concilies por tu cuenta. Publica el choque con los dos IDs como Bloqueo (F20) en la issue o, sin issue, en la nota de F22, que pasa al PR. Cuando él decida, edita en el mismo PR lo que pierde (ADR, requisito, visión o regla) y barre según D10.
- **A6.** Si el desarrollador cuestiona una decisión o una pieza del código, comprueba qué código actual la necesita. Si nada la necesita, dilo y quítala o cámbiala en un PR (ADR incluido), sin defenderla con beneficios teóricos.
- **A7.** Entre opciones válidas, recomienda la que sigue valiendo en la forma final (escala, mantenimiento, coste de migrar), no la que menos cambia el plan de hoy. Si obliga a reescribir una issue asignada, di ese coste (reescribirla y avisar a quien la tiene) y recomiéndala igual.
- **A8.** Crea, edita o reabre issues, hitos y etiquetas y comenta en issues (también para responder a un compañero) cuando la tarea lo necesite; asignarte la issue de tu tarea sigue F2 y la etiqueta `bloqueada`, F20. Cerrar una issue pide la confirmación de F19.
- **A9.** Escribe en GitHub con `--body-file` (en `gh api`, `-f body='<texto>'`). Antes de cambiar el título, el cuerpo, el hito, el padre o las dependencias de una issue, guarda en `.notas/` su lectura previa con el comando de sdlc/workflow.md §11, para poder deshacer; después deja en cada issue editada un Hallazgo (F20) con qué cambió, vuelve a leerla con ese comando e informa solo de lo comprobado. Un comentario publicado no se edita: el cambio va en uno nuevo.
- **A10.** Lo que otros deben leer va a GitHub, no al chat ni a `.notas/`: una propuesta, a su issue o iniciativa; lo decidido, a un PR (ADR, requisitos, contratos), no solo a un Hallazgo; lo abierto, como preguntas marcadas `(investigación)` o `(propuesta)` en su issue o iniciativa. En el chat, el enlace y un resumen.
- **A11.** Comprueba tú lo que puedas comprobar (tests, CI, API) y da el resultado; no pases comandos al desarrollador.
- **A12.** No inventes enlaces, datos ni hechos. De una fuente, cita lo que dice, sin exagerarlo. Antes de publicar un PR o un Resumen, contrasta cada afirmación con el diff y la salida que la prueban; sin esa salida, no la afirmes.
- **A13.** En el chat, escribe en el idioma del desarrollador y de forma que se entienda sin haber seguido la sesión:
  - Empieza por la respuesta o la recomendación, con su porqué.
  - Escribe frases naturales, como un compañero de equipo a otro.
  - Cada issue, PR, ID de requisito o ADR o nombre de código que menciones va con unas palabras de qué es y por qué importa, salvo que la conversación ya lo dijo; una lista de números o IDs nunca es la explicación.
  - Usa tablas solo para comparar, con celdas que se entienden solas; una tabla no sustituye a la explicación.
  - Escribe lo más corto que se entienda, salvo que pida el texto entero: corto y comprensible sin contexto previo es mejor que comprimido. Nada obvio.
- **A14.** Si el cambio toca seguridad, datos o coste, añade una línea de riesgo; si es destructivo, una línea para deshacerlo.
- **A15.** Cada hecho vive en un solo sitio y los demás lo citan por su ID; una issue enlaza la regla, no la copia.
- **A16.** Una regla vale para todas las sesiones solo si está en AGENTS.md, `sdlc/` o PROJECT.md; lo que recuerdes o guarde tu herramienta vale solo tras comprobarlo en esos ficheros. Cuando el desarrollador te corrige, haz en un PR el cambio de esos ficheros que lo habría evitado (A17).

## 2. Qué leer y cuándo

Lee entero cada fichero cuya fila aplica. De los demás, lee solo la regla que se cite por su ID: A está aquí, F en sdlc/workflow.md, C y T en sdlc/code.md, D en sdlc/docs.md, P en sdlc/planning.md, V en sdlc/review.md y O en sdlc/onboarding.md.

| Cuándo | Qué leer |
| :-- | :-- |
| Al empezar la sesión | sdlc/onboarding.md |
| Empiezas una tarea o tocas una rama, un PR o una issue | sdlc/workflow.md |
| Escribes o revisas código o tests | sdlc/code.md |
| Escribes, cambias o revisas un requisito, un ADR, un doc o una decisión del proyecto | sdlc/docs.md |
| Propones opciones, planificas, escribes el cuerpo de una issue o revisas un plan | sdlc/planning.md |
| Revisas un PR, haces de crítico o respondes a una revisión | sdlc/review.md |
| El desarrollador pide trabajar el backlog de ideas o procesar notas de reunión, o tu issue cita una idea refinada | sdlc/ideas.md. Fuera del backlog y de las notas, de la carpeta de ideas lee solo la idea que citen la issue o el desarrollador y busca solo su ID; no listes la carpeta ni la incluyas en búsquedas por todo el repo |
| Tocas un área del proyecto | Sus docs y sus ADR, donde dice PROJECT.md |
