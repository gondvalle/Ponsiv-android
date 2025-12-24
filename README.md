# Ponsiv Android (borrador)

Estructura multi-módulo que replica la app SwiftUI en Android con Jetpack Compose:

- `:core`: modelos serializables, interfaces de repositorio y utilidades.
- `:infrastructure`: `PonsivDataStore` in-memory que implementa todos los repositorios y stub de Recommendations API.
- `:ui-components`: tema Material3 y componentes reutilizables (TopBar, BottomBar, slides de producto/look, hojas de selección).
- `:features`: ViewModels y pantallas Compose para Auth, Feed, Explore, Looks, Perfil, Carrito, Mensajes y Comentarios.
- `:app`: punto de entrada con `PonsivApplication`, `MainActivity` y `RootScreen` con navegación Compose + pestañas.

## Cómo ejecutar

1) Genera el `gradlew` si no existe (`gradle wrapper`) o abre el proyecto en Android Studio para que lo cree.
2) Ejecuta el bootstrap: `./scripts/bootstrap.sh`
3) Compila y tests rápidos: `./scripts/verify.sh`

## Notas

- Los datos se sirven desde `PonsivDataStore` en memoria; reemplaza por Room/DataStore y clientes reales cuando el backend esté listo.
- La app está localizada en español por defecto.
- Las rutas de navegación básicas están mapeadas en `app/ui/navigation/Destinations.kt`; amplía según crezcan las features.
