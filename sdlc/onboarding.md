# Onboarding

Prepara el entorno del desarrollador cuando falta `.onboarding/state.md` o le falta una de sus claves.

- **O1.** Haz solo los pasos cuya clave falta en `.onboarding/state.md` (`github_username`, `git_identity`, `gh_auth`, `gh_read_test`, `toolchain_check`, `build_check`), en el orden de la tabla, y escribe cada clave en cuanto la confirmes; las demás claves del fichero no cuentan.
- **O2.** Haz cada paso como dice la tabla; el login de `gh` es interactivo y lo ejecuta el desarrollador, y tú instalas o configuras algo solo con su sí.
- **O3.** Si un paso falla o el desarrollador lo rechaza, guarda las claves ya confirmadas, di qué paso falló y para; no empieces ninguna tarea hasta tener todas las claves. `.onboarding/` nunca se commitea.

| Paso | Qué haces | Clave al confirmarlo |
| :-- | :-- | :-- |
| 1 | Pregunta el usuario de GitHub del desarrollador. | `github_username: <usuario>` |
| 2 | Ejecuta `git config user.name` y `git config user.email`: si los dos tienen valor, enséñalos y pide que los confirme; si falta uno, propón valores y configúralos tras su sí. | `git_identity: confirmed` |
| 3 | Ejecuta `gh --version`; si falta `gh`, pide al desarrollador que lo instale. Comprueba que `gh auth status` muestra la cuenta `github_username` con el scope `repo`; si muestra otra cuenta, para. Sin sesión, el desarrollador ejecuta `gh auth login --hostname github.com --web`; sin `repo`, `gh auth refresh --hostname github.com --scopes repo`. | `gh_auth: confirmed` |
| 4 | Ejecuta `gh issue list --repo <repo de PROJECT.md> --limit 1`; termina sin error. | `gh_read_test: passed` |
| 5 | Ejecuta la comprobación del toolchain de PROJECT.md; si falla, di qué falta y cómo configurarlo. | `toolchain_check: passed` |
| 6 | Ejecuta la suite completa de PROJECT.md; pasa. | `build_check: passed` |
