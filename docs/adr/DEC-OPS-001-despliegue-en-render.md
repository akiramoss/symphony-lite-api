# DEC-OPS-001 — Despliegue público en Render con la web servida por la API

## Contexto
La beta tiene que poder usarse fuera de `localhost`. Desde la red del desarrollador no salen los túneles (Cloudflare) y la publicación no puede depender de que su ordenador esté encendido.

## Decisión
- Symphony DEBE publicarse en Render con el Blueprint `render.yaml`: un servicio web Docker y una base de datos PostgreSQL, en el plan gratuito.
- Donde no haya nginx delante, como en Render, la imagen de la API DEBE incluir la web compilada y servirla.
- La API DEBE leer la conexión a la base de datos por partes (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`) y el puerto de `PORT`, que es lo que da Render.

## Alternativas descartadas
- Túnel de Cloudflare desde el ordenador del desarrollador: su red lo bloquea y depende de que el ordenador esté encendido.
- Fly.io con su plan gratuito de 5 $ de uso al mes: no se duerme ni caduca, pero el desarrollador eligió Render.
- Web y API como dos servicios en Render: obliga a un proxy o a CORS entre dos dominios.

## Consecuencias
- En el plan gratuito, el servicio se duerme tras 15 minutos sin tráfico y tarda alrededor de un minuto en despertar, y la base de datos caduca a los 30 días de crearse.
- El CI prueba la API sirviendo la web, igual que en Render, además de `docker compose` con nginx.
- `docker compose` sigue sirviendo la web con nginx en local.
