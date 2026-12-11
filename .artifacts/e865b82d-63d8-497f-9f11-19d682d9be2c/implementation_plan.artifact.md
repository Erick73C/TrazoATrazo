# Rediseño del Home - Menú Principal

Rediseñar la sección inferior del `HomeScreen` para incluir un menú principal con 5 botones (Mis Creaciones, Dibujos, Colorear, Jardín y Coleccionables), reemplazando la vista directa de categorías por una navegación interna.

## User Review Required

> [!IMPORTANT]
> - Se ha añadido un estado interno en `HomeScreen` para alternar entre el Menú Principal y la vista de Dibujos (Categorías).
> - Se ha removido el botón de "Mis Creaciones" (cuadro con 🖼️) del Header para evitar duplicidad, ya que ahora es un botón destacado en el menú.
> - Se añaden placeholders para las rutas de "Colorear", "Jardín" y "Coleccionables".

## Proposed Changes

### [Navigation]

#### [MODIFY] [Routes.kt](file:///C:/Users/erick/AndroidStudioProjects/TrazoATrazo/app/src/main/java/com/example/trazoatrazo/navigation/Routes.kt)
Añadir constantes para las nuevas secciones: `COLORING`, `GARDEN`, `COLLECTIBLES`.

### [Presentation]

#### [MODIFY] [HomeScreen.kt](file:///C:/Users/erick/AndroidStudioProjects/TrazoATrazo/app/src/main/java/com/example/trazoatrazo/presentation/home/HomeScreen.kt)
- Añadir estado `showCategories` para controlar qué mostrar bajo el mensaje de bienvenida.
- Remover el botón de "Galería/Mis Creaciones" del `HomeHeader`.
- Implementar el componente `HomeMenu` con el diseño solicitado:
    - Botón destacado para "Mis Creaciones".
    - Grid de 4 botones: "Dibujos", "Colorear", "Jardín de Colección", "Dibujo de Coleccionables".
- Añadir un botón de "Regresar" en la vista de categorías para volver al menú.

## Verification Plan

### Automated Tests
- No hay tests automatizados específicos para UI en este momento, se verificará visualmente.

### Manual Verification
1. Abrir la app y verificar que se muestra el nuevo menú principal debajo del mensaje del día.
2. Hacer clic en "Mis Creaciones" y verificar que navega a la galería de creaciones.
3. Hacer clic en "Dibujos" y verificar que muestra las categorías y el pager como antes.
4. Verificar que en la vista de dibujos existe una forma de volver al menú principal.
5. Los botones de Colorear, Jardín y Coleccionables mostrarán un aviso de "Próximamente" o similar por ahora.
