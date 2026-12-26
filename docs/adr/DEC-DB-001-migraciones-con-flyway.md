# DEC-DB-001 — Migraciones de esquema con Flyway

## Contexto
Hasta diciembre de 2026 Hibernate generaba las tablas con `ddl-auto: update`. Funciona con una base vacía, pero con datos no añade columnas NOT NULL, no cambia longitudes ni rehace los CHECK de los enums (#20), y la base de Render ya tiene usuarios. Además, la base tiene que poder recrearse o moverse de plan sin perder el esquema (#42). El desarrollador eligió Flyway el 26/12/2026.

## Decisión
- El esquema DEBE cambiarse solo con migraciones SQL versionadas en `src/main/resources/db/migration`, con nombre `V<n>__<descripcion>.sql`, que Flyway aplica al arrancar la API.
- Una migración publicada en `master` NO DEBE editarse: cada cambio va en una migración nueva.
- Hibernate DEBE arrancar con `ddl-auto: validate`: comprueba que las entidades encajan con el esquema y nunca lo cambia.
- `V1__initial_schema.sql` es el esquema que generaba Hibernate, sacado con `pg_dump` de la base de los tests. Una base que ya tenga esas tablas sin historial de Flyway (la de Render) DEBE marcarse como versión 1 sin ejecutar V1 (`baseline-on-migrate`), para no tocar sus datos.

## Alternativas descartadas
- Seguir con `ddl-auto: update`: no sirve con datos, como se vio en #19.
- Liquibase: más potente (rollbacks, formatos XML o YAML), pero más complejo de lo que Symphony necesita.

## Consecuencias
- Cambiar una entidad obliga a escribir su migración en el mismo PR; si no, la API no arranca (la validación falla) y los tests lo detectan.
- Los tests con Testcontainers y `docker compose` crean la base con las migraciones, igual que una base nueva en producción.
- Flyway corre antes que Hibernate: en una base existente el baseline crea `flyway_schema_history` aunque después `validate` falle; deshacerlo es borrar esa tabla.
- `validate` solo comprueba tablas, columnas y tipos, no CHECK, UNIQUE ni claves foráneas. Que V1 coincide con la base de Render se deduce de que las entidades no han cambiado desde que se creó; tras el primer despliegue con Flyway conviene comparar un `pg_dump --schema-only` de Render con V1.
- Una base local de `docker compose` creada con entidades antiguas también se marcaría como V1: si viene de antes de Flyway, hay que recrear su volumen (`docker compose down -v`).
