# Glosario

- **Usuario** (`User`): persona registrada con un `username` y un `email` únicos.
- **Token**: credencial firmada que emite la API al registrarse o iniciar sesión y que identifica al usuario en cada petición.
- **Space** (`Space`): banda, jam session o proyecto de músicos, con un dueño, miembros y plazas abiertas.
- **Dueño** (`owner`): usuario que creó un space; es miembro y el único que gestiona sus plazas.
- **Plaza abierta** (`OpenPosition`): instrumento que busca un space, con el nivel mínimo que pide.
- **Perfil**: ciudad, bio, instrumentos con nivel y géneros de un usuario.
- **Catálogo**: listas cerradas de instrumentos, niveles, géneros y tipos de space que admite la API.
- **Interacción** (`Interaction`): registro de una acción de un usuario sobre un space, con su tipo (`InteractionType`) y su instante.
- **Spaces top**: ranking de spaces por interacciones JOIN de siempre.
- **Spaces en tendencia**: ranking de spaces por interacciones JOIN recientes.
