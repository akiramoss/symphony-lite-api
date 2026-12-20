# DEC-OPS-001 — Despliegue público en Render con la web servida por la API

## Contexto
La beta tiene que poder usarse fuera de `localhost`. Desde la red del desarrollador no salen los túneles (Cloudflare) y la publicación no puede depender de que su ordenador esté encendido.

## Decisión
- Symphony DEBE publicarse en Render con el Blueprint `render.yaml`: un servicio web Docker y una base de datos PostgreSQL, en el plan gratuito.
- Donde no haya nginx delante, como en Render, la imagen de la API DEBE incluir la web compilada y servirla.
- Cada push a `master` con el CI en verde DEBE desplegarse: el último job del CI llama al Deploy Hook del servicio, guardado en el secreto `RENDER_DEPLOY_HOOK` del repo, con el commit probado. El servicio no está enlazado a GitHub; `autoDeployTrigger` de `render.yaml` está a `off` para que, si un día se enlaza, no despliegue dos veces cada push.
- La API DEBE leer la conexión a la base de datos por partes (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`) y el puerto de `PORT`, que es lo que da Render.

## Alternativas descartadas
- Túnel de Cloudflare desde el ordenador del desarrollador: su red lo bloquea y depende de que el ordenador esté encendido.
- Fly.io con su plan gratuito de 5 $ de uso al mes: no se duerme ni caduca, pero el desarrollador eligió Render.
- Web y API como dos servicios en Render: obliga a un proxy o a CORS entre dos dominios.

## Consecuencias
- En el plan gratuito, el servicio se duerme tras 15 minutos sin tráfico y tarda alrededor de un minuto en despertar, y la base de datos caduca a los 30 días de crearse.
- El CI prueba la API sirviendo la web, igual que en Render, además de `docker compose` con nginx.
- `docker compose` sigue sirviendo la web con nginx en local.
- Si falta el secreto `RENDER_DEPLOY_HOOK`, el CI avisa y Render no despliega; quien tenga acceso a Render puede desplegar a mano con «Manual Deploy».
