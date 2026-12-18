# DEC-AUTH-001 — Autenticación con JWT sin estado

## Contexto
La API necesita saber qué usuario hace cada petición sin que el cliente elija ids de usuario. El frontend web y futuros clientes la llaman por HTTP.

## Decisión
- La API DEBE autenticar con email y contraseña y emitir un JWT firmado con HS256, con el id del usuario en `sub` y una caducidad configurable.
- La API NO DEBE guardar sesiones: cada petición se valida solo con la firma y la caducidad del token.
- La clave de firma DEBE venir de la variable de entorno `JWT_SECRET` y tener al menos 32 bytes.
- Las contraseñas DEBEN guardarse con BCrypt, que solo admite 72 bytes; la API DEBE rechazar las más largas antes de cifrarlas.

## Alternativas descartadas
- Sesiones en el servidor con cookie: obliga a guardar estado y a proteger contra CSRF.
- Token opaco guardado en base de datos: una consulta extra por petición.

## Consecuencias
- Un token sigue siendo válido hasta que caduca; cerrar sesión en el cliente consiste en borrarlo.
- Cambiar `JWT_SECRET` invalida todos los tokens emitidos.
- Spring Security valida el token en un filtro; sus errores (401) se traducen al formato de error común de la API a través del manejador global.
