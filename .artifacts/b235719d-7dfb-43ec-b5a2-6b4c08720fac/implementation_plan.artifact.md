# Añadir Nuevos Temas (Púrpura Profundo, Lima Cíber, Lavanda Gélida)

Este plan detalla la implementación de tres nuevos temas visuales para la aplicación TrazoATrazo, integrándolos en el sistema de temas existente y configurando sus efectos de fondo dinámicos.

## Cambios Propuestos

### Componente: UI Theme

#### [MODIFY] [AppTheme.kt](file:///C:/Users/erick/AndroidStudioProjects/TrazoATrazo/app/src/main/java/com/example/trazoatrazo/ui/theme/AppTheme.kt)
- Añadir `MIDNIGHT_PURPLE`, `LIME_CYBER` y `FROST_LAVENDER` al enum `AppTheme` con sus respectivos nombres, emojis y descripciones.

#### [MODIFY] [ThemeColorScheme.kt](file:///C:/Users/erick/AndroidStudioProjects/TrazoATrazo/app/src/main/java/com/example/trazoatrazo/ui/theme/ThemeColorScheme.kt)
- Definir los objetos `midnightPurpleScheme`, `limeCyberScheme` y `frostLavenderScheme` con sus paletas de colores.
- Actualizar `themeColorSchemeFor` para incluir los nuevos temas.

### Componente: Backgrounds

#### [MODIFY] [BackgroundConfig.kt](file:///C:/Users/erick/AndroidStudioProjects/TrazoATrazo/app/src/main/java/com/example/trazoatrazo/ui/background/BackgroundConfig.kt)
- Añadir configuraciones por defecto (partículas activas, intensidad, grano, etc.) para los nuevos temas en `defaultBackgroundConfigFor`.

#### [MODIFY] [BackgroundGrain.kt](file:///C:/Users/erick/AndroidStudioProjects/TrazoATrazo/app/src/main/java/com/example/trazoatrazo/ui/background/BackgroundGrain.kt)
- Definir la posición de los "Glows" en `defaultGlowsFor`.
- Mapear los colores de glow, partículas, estrellas y pétalos en sus respectivas funciones (`glowColor`, `particleColor`, `starColor`, `petalBaseColor`).

#### [MODIFY] [BackgroundParticles.kt](file:///C:/Users/erick/AndroidStudioProjects/TrazoATrazo/app/src/main/java/com/example/trazoatrazo/ui/background/BackgroundParticles.kt)
- Asignar el tipo de partícula especial para cada tema en `specialParticleTypeFor`.

## Plan de Verificación

### Verificación Manual
- Compilar la aplicación y navegar a la pantalla de Ajustes.
- Seleccionar cada uno de los nuevos temas y verificar:
    - Que los colores de la UI cambien correctamente.
    - Que el fondo dinámico (partículas, brillo, grano) se vea acorde al tema.
    - Que el texto sea legible en cada configuración.
