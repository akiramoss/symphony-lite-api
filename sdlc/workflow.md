# Flujo: issue, rama, PR y cierre

## 1. Empezar
- **F1.** Haz `git pull --rebase origin <principal>`, con la rama principal que da PROJECT.md, y pasa la suite (PROJECT.md); si falla sobre la principal recién actualizada, para y avisa: no construyas sobre una principal rota.
- **F2.** Lee la issue con sus comentarios (`gh issue view <n> --comments`), su padre y su hito (§11); si no tiene persona asignada, asígnatela (`gh issue edit <n> --add-assignee "@me"`, o `--assignee "@me"` si creas tú la issue de tu tarea); si es de otro, para y dilo, sin cambiar sus personas asignadas.
- **F3.** Si existe `.notas/issue-<n>.md`, léelo: es lo que dejó la sesión anterior.

## 2. Antes de escribir
- **F5.** Responde para ti qué existe ya (requisitos, ADR, código, tests), qué se pide en 1-2 frases, si el código contradice los docs (F21) y si basta con menos código, con reutilizar algo o con un cambio de datos. Después haz la tabla de criterios, que vive en el Plan: una fila por criterio de la issue, por cada DEBE y NO DEBE de los requisitos y ADR que cita y por cada contrato que la tarea crea o cambia, formato guardado incluido (C1), marcada «cubierto» (con el test que lo comprobará), «pendiente» (solo si depende de algo que entrega otra issue o de código que aún no existe; cítalo) o «choque» (con los IDs). Dejar fuera un criterio por otro motivo es alcance (A3). Un «choque», un recorte de alcance o un dato que el contexto no fija te hace parar y preguntar (A5, A17). Un «pendiente» va al Plan, al PR y al Resumen, y la issue sigue abierta (F18); con alguno, no escribas que todos los criterios están cubiertos.
- **F6.** Publica siempre el Plan (F20) en la issue (sin issue, en `.notas/`, y lo copias al cuerpo del PR) antes de escribir código; solo la espera es condicional: espera respuesta solo en los casos de A17. El silencio o un «¿ok?» no responden la pregunta. En otro caso, escribe tests y código sin esperar, pasa F27 y abre el PR: el desarrollador revisa allí.
- **F7.** Si toca más de un dominio, un contrato o un ADR, o no cabe en un asunto de commit, pártelo en issues hijas (P21) o en commits que dejan cada uno la principal en verde, con sus tests y docs (F13); ordénalos para que cada uno sirva solo (primero lo genérico, después los datos y al final la conexión) y marca cada uno en el cuerpo con `Parte 2/3 de <objetivo>`.

## 3. Commits
- **F8.** Trabaja en una rama corta `issue-<n>`, o `sin-issue-<tema>` si no hay issue; créala con `git switch -c <rama> origin/<principal>` tras F1, o vuelve a ella si ya existe.
- **F9.** Usa Conventional Commits, con asunto y cuerpo en el idioma que fija PROJECT.md: `<type>(<scope>): <asunto en imperativo>`; `<scope>` es el código de dominio en minúsculas o el componente tocado; cuerpo de 1-5 líneas con qué y por qué, `Refs: <IDs REQ y DEC tocados>` y un `Refs #<n>` por issue en todos los commits (sin issue, A2); nunca `Closes`, `Fixes` ni `Resolves`, porque cerrar lo decide el desarrollador (F19).
- **F10.** Tests, código y docs de un comportamiento se escriben en el orden de T6 y van en el mismo commit; los requisitos y contratos de un hito pueden ir antes, en un PR `docs`.
- **F11.** Commitea solo lo de la tarea: ni secretos, ni salida de build, ni `.notas/`, `.onboarding/`, ficheros temporales o configuración de herramientas.
- **F12.** En la rama del PR puedes hacer amend y `git push --force-with-lease`, y aplasta los commits si uno usa un ID con su significado viejo; en la principal, nunca: su historia no se reescribe y un commit suyo se deshace con `git revert` (F17).
- **F25.** No reformatees, reordenes ni reformules texto que la tarea no toca; un cambio masivo de formato o de nombres va en su propio PR.

## 4. PR
- **F13.** Antes de cada push: `git pull --rebase origin <principal>` (en un conflicto conserva lo de ambos lados, salvo F24), la suite en cada commit nuevo, no solo en el último (`git rebase -x "<comando de la suite>" origin/<principal>`; PROJECT.md da el comando), las colisiones de IDs (D17) y la lista de §10; si el rebase pidió cambios, haz amend. El PR pega la línea de resultado de la suite en el último commit; sin ella, escribe «suite no ejecutada».
- **F14.** Tras la revisión de F27, abre el PR contra la principal. Su cuerpo lleva `Refs #<n>` (sin issue, la línea `Sin issue:` de A2), el enlace al Plan (sin issue, el Plan copiado, F6) con solo las filas de la tabla de criterios que cambiaron y el nombre real de cada test, las líneas de resumen en rojo de T6, la evidencia de F13 y el veredicto de F27. Las iteraciones siguientes van a la misma rama y al mismo PR. Espera al run del CI de tu último commit (§11): si sale rojo, corrígelo en la rama y vuelve a F13; si no aparece en un minuto o no hallas la causa, para y avisa.
- **F15.** Con el CI en verde y la revisión de F27 sin hallazgos bloqueantes, fusiona el PR con un merge commit (A1), espera al CI de la principal (F17) y da el enlace al desarrollador.
- **F16.** Lee la revisión por la API (comentarios de línea, generales y reviews, §11), responde en cada hilo nombrando el código o los llamadores actuales que motivan tu respuesta, aplica los cambios en la misma rama con F13 y F14 y vuelve a F15; si un comentario cambia el Plan publicado, sigue F21.
- **F17.** Tras el merge, espera al CI de la principal; si sale rojo, abre un PR con `git revert` (asunto `revert: <asunto original>`, cuerpo `Revierte <hash corto>: <motivo>`, los mismos `Refs`), publica un Hallazgo con el hash y el enlace del run y rehaz el cambio con la corrección, el mismo asunto y los mismos IDs. Si el CI del revert sale rojo o no hallas la causa, para y avisa; si el cambio rehecho vuelve a romper la principal, reviértelo y para.
- **F26.** Mientras un PR espera revisión o merge, sigue con otra tarea que no dependa de él. Una tarea que depende de un PR sin fusionar espera a ese merge.

## 5. Cerrar
- **F18.** Tras el merge, publica el Resumen (F20) con los hashes finales en la principal (el merge con rebase los cambia), comprueba con `gh issue view <n> --comments` que está publicado e informa al desarrollador (A13) con el enlace y lo que decidiste tú (A3). Si queda algún «pendiente» (F5), la issue sigue abierta. Si la sesión acaba con el PR sin fusionar, publica un Hallazgo de una línea con el enlace del PR y los pendientes, y no preguntes por el cierre (F19).
- **F19.** Pregunta «¿Doy por terminada la #<n>?»; solo con un sí, cierra con `gh issue close <n> --comment "Terminada: <hashes>"`, comprueba que el estado es `CLOSED` (§11) y borra la nota local. Sin un sí, la issue sigue abierta; el desarrollador también puede cerrarla él.

## 6. Comentarios en la issue
- **F20.** Escribe cada campo en una línea, con `ninguno` si está vacío, y que se entienda sin haber seguido la tarea (A13). Plan: comprensión en 1-2 frases, tabla de criterios (F5), opciones si A17 las pide, tests y commits. Hallazgo: qué, IDs y decisión (o «pendiente»). Bloqueo: qué impide avanzar y qué hace falta, más la etiqueta `bloqueada`; cuando se resuelva, quita la etiqueta y publica la decisión como Hallazgo. Resumen: commits en la principal, pendiente e issues derivadas.
- **F21.** Publica un Hallazgo ante un código que contradice lo documentado (D1), una ambigüedad resuelta o un cambio de alcance. No arregles un desajuste en silencio: la corrección que elija el desarrollador va en un commit `fix` con su test, en una issue `bug` nueva (P20) salvo que él diga otra cosa. Si al implementar el Plan publicado resulta erróneo, para, publica un Hallazgo con el Plan nuevo y sigue F6.

## 7. Notas locales
- **F22.** `.notas/issue-<n>.md` (sin issue, `.notas/sin-issue-<tema>.md`, con el tema en 2-4 palabras en kebab-case, que renombras al tener issue) guarda solo el estado para la sesión siguiente, las lecturas previas de A9 y, sin issue, el Plan (F6); añade al final, con fecha y hora en cada entrada, y nunca lo commitees. Una nota `sin-issue` se borra tras el merge de su PR o si la tarea se abandona.

## 8. Prototipos
- **F23.** Un prototipo o experimento «aparte» va en una rama o worktree local: sin push, sin PR, sin tocar issues ni ficheros versionados de la principal (para ignorar ficheros usa `.git/info/exclude`, no `.gitignore`); al terminar, di la ruta y cómo probarlo.

## 9. Cuándo parar
- **F24.** Para y pregunta en los casos de A17, si hay cambios sin commit que no hiciste, si un conflicto de rebase deja dos comportamientos contradictorios o si falla un test sin relación con tu cambio. Parar es avisar al desarrollador y no hacer nada más en la tarea hasta que responda.

## 10. Revisión y DoD del PR
- **F27.** El autor no se revisa solo. Antes de abrir el PR, lanza un revisor con contexto limpio que sigue V7; si tu herramienta no permite un agente aparte, haz tú una pasada separada que empieza releyendo solo las entradas de V7, y dilo en el PR. Si hay un revisor automático disponible, ejecútalo también. Arregla cada hallazgo o justifícalo en el PR, que pega el veredicto. En una iteración de F16, repítelo solo si el diff cambia algo más que lo que pidió la revisión.

Antes de cada push (F13), y el revisor en F27, comprueba en el diff:
- [ ] El diff solo toca lo de la tarea y no reformatea texto ajeno (F11, F25).
- [ ] Cada tipo, campo, método, parámetro o comprobación nuevo tiene un llamador actual y aporta algo; lo que dejó de usarse está borrado (C4).
- [ ] No hay dependencias sin usar ni constantes o reglas repetidas (C14, C15).
- [ ] Ningún supuesto de hoy queda en código, tests o docs, y ningún test fija lo provisional (C3, T3, D4).
- [ ] Los contratos están completos y con ejemplo; la validación está en la frontera y sus errores nombran fichero, ruta e id (C1, C19).
- [ ] Cada fila de la tabla de criterios coincide con el diff y cada test con un ID comprueba esa obligación (F5, T2).
- [ ] El cuerpo del PR cumple A12 y F13.
- [ ] Lo obsoleto está borrado, no hay texto copiado de otro doc y los docs e issues que contradicen el cambio están barridos (D9, D10, D21).
- [ ] Los commits llevan `Refs:` con cada ID tocado y `Refs #n`, y ninguno usa un ID con su significado viejo (F9, F12, D17).
- [ ] El informe dice «Decidí yo», los supuestos y, si aplica, el riesgo y cómo deshacer (A3, A14).

**DoD del PR:** veredicto de F27 en el PR; CI verde en el último commit; PR fusionado y CI de la principal en verde; enlace dado al desarrollador; cada hilo de revisión respondido; tras el merge, Resumen con los hashes en la principal y la pregunta de cierre, o el Hallazgo de F18 si la sesión acaba antes (F14-F19).

## 11. Comandos gh
Pasa cada cuerpo con `--body-file` desde un fichero temporal fuera del repo y bórralo después (A9, F11); `gh issue close` no acepta `--body-file`, así que su comentario va en `--comment`, y en `gh api` el texto va en `-f body='<texto>'`. `gh api` rellena `{owner}/{repo}` con el repo actual. `gh milestone` no existe: los hitos van por `gh api`.

| Para | Comando |
| :-- | :-- |
| Leer una issue antes y después de editarla (F2, A9) | `gh issue view <n> --json title,body,labels,milestone,assignees,parent,blockedBy` |
| Crear una issue hija (P21) con etiqueta, hito y dependencia | `gh issue create --title "<título>" --body-file <fichero> --label <etiqueta> --milestone "<hito>" --parent <p> --blocked-by <m>` |
| Poner padre | `gh issue edit <n> --parent <p>` |
| Poner una dependencia | `gh issue edit <n> --add-blocked-by <m>` |
| Poner hito | `gh issue edit <n> --milestone "<hito>"` |
| Leer los hitos (objetivo y fecha) | `gh api repos/{owner}/{repo}/milestones` |
| Crear un hito (A8, P11) | `gh api repos/{owner}/{repo}/milestones -f title='<hito>' -f description='<objetivo>' -f due_on='<AAAA-MM-DD>T00:00:00Z'` |
| Comentarios generales del PR | `gh pr view <pr> --comments` |
| Comentarios de línea del PR | `gh api --paginate repos/{owner}/{repo}/pulls/<pr>/comments` |
| Reviews del PR | `gh api --paginate repos/{owner}/{repo}/pulls/<pr>/reviews` |
| Comentar una línea del PR (V5) | `gh api repos/{owner}/{repo}/pulls/<pr>/comments -f body='<texto>' -f commit_id=<hash completo> -f path=<ruta> -F line=<n>` |
| Responder en un hilo de línea | `gh api repos/{owner}/{repo}/pulls/<pr>/comments/<id>/replies -f body='<texto>'` |
| Run del CI de un commit | `gh run list --commit <hash completo> --json databaseId,status,conclusion,url` |
| Esperar a que termine un run | `gh run watch <databaseId> --exit-status` |
| Buscar issues duplicadas | `gh issue list --state all --search "<palabras clave>"` |
| Comprobar el estado | `gh issue view <n> --json state --jq .state` |
