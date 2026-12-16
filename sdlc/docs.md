# Documentación del proyecto

Reglas para los requisitos, los ADR, el glosario y los demás docs del proyecto. Dónde vive cada uno lo dice PROJECT.md.

## 1. Qué se documenta

- **D1.** Los docs del proyecto describen lo decidido: lo implementado, los requisitos y contratos de un hito planificado y los ADR. Lo documentado que el código aún no cumple es trabajo pendiente de su issue; un desajuste es código que contradice lo documentado (F21).
- **D2.** No documentes lo que se lee en el código (firmas, campos, algoritmos), salvo un contrato, que lleva su forma completa y un ejemplo (C1).
- **D3.** No escribas en los docs planes, historia, notas de reunión, changelogs, notas de «actualizado el», tutoriales de herramientas, preguntas abiertas, «trabajo futuro», referencias a issues o a ideas, a quién pertenece un fichero o una tarea, ni quién decidirá algo: lo abierto va a su iniciativa (A10) y la historia la guarda git.
- **D4.** Un requisito describe la forma final, sin limitaciones que solo son ciertas hoy, como un número fijo de instancias o una elección provisional (C3).
- **D5.** No escribas requisitos para lo obvio ni para lo que ya dice otro requisito o ADR: cita su ID.
- **D6.** Escribe explícitas las barreras de arquitectura: qué módulo no conoce a qué otro.
- **D7.** No decidas sobre lo que el producto no controla, como el tiempo que dedica cada usuario: diseña para un valor medio.
- **D8.** Escribe lo menos posible de lo que cambiaría al implementar otra cosa.
- **D9.** Si cambia un comportamiento, edita su requisito en su sitio; si desaparece, bórralo con sus tests; nada de notas de «antes» ni marcas de obsoleto, y lo obsoleto se borra en el mismo PR.
- **D10.** Si cambia una decisión, cambia su ADR y, en el mismo PR, barre los docs (con grep) y las issues abiertas (`gh issue list --state open --limit 500 --json number,body --jq '.[] | select(.body | contains("<término>")) | .number'`; `--search` no encuentra textos con guion bajo) que la contradicen; dos ADR nunca afirman lo contrario. Edita las issues según A9.

## 2. ADR

- **D11.** Escribe un ADR solo si el desarrollador lo decidió y se cumplen todas: afecta a más de un componente o fija la dirección de la arquitectura o del producto; no se ve en el código ni está ya en otro doc (búscalo con grep); revertirlo exige migrar o reescribir varias partes; hubo alternativas reales. El stack, el proceso, las convenciones de código y los términos no son ADR: van a PROJECT.md, `sdlc/` y el glosario. Si un ADR deja de cumplir esto, bórralo en un PR (A17).
- **D12.** Nombra el fichero `DEC-<DOM>-<NNN>-<titulo-kebab>.md` (el título admite una forma corta); empieza con `# DEC-<DOM>-<NNN> — <Título>` y lleva Contexto (≤3 frases), Decisión (enunciados normativos, D15), Alternativas descartadas (opcional, una línea cada una) y Consecuencias (lo que impone al código y a los docs); al final admite `En la práctica:` con ejemplos breves no normativos. Sin estado, fecha, responsable ni decisor.
- **D13.** Un ADR cita otros ADR o la visión, nunca IDs de requisitos ni issues.

## 3. Requisitos, dominios e IDs

- **D14.** Escribe cada requisito como `#### REQ-<DOM>-<NNN> — <Título>` y un enunciado de 1-3 frases, sin más campos; la justificación va a su ADR. `<NNN>` son 3 dígitos con ceros a la izquierda, únicos en su dominio y su tipo (REQ o DEC); los requisitos de un fichero se agrupan bajo encabezados `##` si hace falta.
- **D15.** Usa como normativas solo las palabras de RFC 2119 DEBE, NO DEBE, DEBERÍA (la excepción lleva su motivo) y PUEDE, con el mismo valor en plural, en mayúsculas y solo en requisitos y ADR; en minúscula no son normativas, y DEBERÁ, NO DEBERÁ, REQUERIDO, RECOMENDADO y OBLIGATORIO no se usan.
- **D16.** Un fichero de dominio se llama `<nombre-del-dominio>.md`, en kebab-case, y empieza con `# <Nombre>`, `Domain: <CÓDIGO>` (2-8 mayúsculas, único en el proyecto) y `Scope: <una línea>`. Un REQ usa un dominio con fichero y un DEC uno registrado (línea `Domain:` o nombre de un ADR); el primer REQ de un dominio que solo tiene ADR crea su fichero en el mismo commit. Crea un dominio solo si nada encaja en un Scope existente sin volverlo incoherente (A17); si un fichero mezcla lo que ya no encaja en su Scope, divídelo.
- **D17.** Antes de cada push con IDs nuevos, busca por dominio y tipo el mayor ID usado alguna vez en la rama principal (`git grep` en `origin/<principal>` y `git log origin/<principal> --format=%B`) y renumera por encima de él tus IDs que aún no están en ella, en docs, tests y commits; un ID publicado no se renumera y uno borrado no se reutiliza. Si otro commit creó tu dominio nuevo o uno cuyo Scope cubre el tuyo, para y avisa antes del push.

## 4. Estilo

- **D18.** Escribe docs, IDs, identificadores de código, claves y nombres de fichero en el idioma que fija PROJECT.md para cada uno; describe lo que hace el sistema en voz activa y en presente; lo que cabe en una frase ocupa una.
- **D19.** No uses adjetivos subjetivos (intuitivo, fluido, robusto, potente, fácil, simple, rico, divertido, innovador, flexible), adverbios vagos (bastante, mayormente, relativamente, generalmente, básicamente, idealmente) ni cantidades sin límite (rápido, lento, grande, pequeño, muchos, pocos, «etc.»): pon un criterio comprobable o quítalas.
- **D20.** Usa los términos del glosario; un término nuevo se define solo allí, en una línea, y ningún otro doc lo redefine.
- **D21.** Cita por ID en texto plano, sin enlaces Markdown entre docs salvo en un README, y solo si sin la cita no se entiende; nunca copies texto de otro doc.

## 5. Definición de hecho

### ADR

- [ ] Lo decidió el desarrollador y cumple todas las condiciones de D11.
- [ ] Tiene el nombre y las secciones de D12, sin estado, fecha, responsable ni decisor.
- [ ] Cita solo otros ADR o la visión, sin IDs de requisitos ni issues (D13).
- [ ] En el mismo PR quedan barridos los docs y las issues abiertas que lo contradicen (D10).

### Requisito

- [ ] Sigue el formato de D14, sin justificación.
- [ ] Describe la forma final, sin limitaciones de hoy (D4).
- [ ] Cada enunciado normativo (D15) se comprueba con un test (T2).
- [ ] No es obvio ni repite otro requisito o ADR (D5).
- [ ] Usa los términos del glosario y ninguna palabra de D19 (D19, D20).
