# ✏️ Trazo a Trazo

App de Android hecha con **Kotlin** y **Jetpack Compose** que muestra dibujos animados construidos 100% con `Canvas` — sin imágenes externas ni librerías de gráficos. Cada dibujo se traza punto a punto frente al usuario, como si una mano invisible lo estuviera dibujando en tiempo real.

Es un proyecto personal / de regalo, organizado en categorías temáticas (Flores, Cartoons, Animales, Especial, Primavera, Invierno), con una galería de recuerdos, un editor de pixel art, un módulo de dibujos para colorear y un sistema de temas completamente dinámico.

> Repo: [`Erick73C/TrazoATrazo`](https://github.com/Erick73C/TrazoATrazo) · rama `master` · **v5.0**

---

## 📦 Contenido

- [¿Qué es Trazo a Trazo?](#-qué-es-trazo-a-trazo)
- [Categorías disponibles](#-categorías-disponibles)
- [Stack y tecnologías](#-stack-y-tecnologías)
- [Arquitectura](#-arquitectura)
- [Estructura de carpetas](#-estructura-de-carpetas)
- [Sistema de temas y personalización](#-sistema-de-temas-y-personalización)
- [Editor de Pixel Art](#-editor-de-pixel-art)
- [Dibujos para Colorear](#-dibujos-para-colorear)
- [Cápsulas del Tiempo, Eventos y Racha de uso](#-cápsulas-del-tiempo-eventos-y-racha-de-uso)
- [Audio](#-audio)
- [Puesta en marcha](#-puesta-en-marcha)
- [Cómo agregar un nuevo dibujo](#-cómo-agregar-un-nuevo-dibujo)
- [Patrón estándar de animación](#-patrón-estándar-de-animación)
- [Aprendizajes clave](#-aprendizajes-clave)
- [Roadmap](#-roadmap)

---

## 🎨 ¿Qué es Trazo a Trazo?

La idea central: cada dibujo se construye **trazo a trazo** frente al usuario, con su propia secuencia, velocidad y estilo de animación, usando únicamente `Canvas` de Compose (paths, curvas bézier, líneas, `Animatable`).

Además de los dibujos animados, la app incluye:

- 🖼️ **Galería de Recuerdos** — fotos organizadas por categoría en formato polaroid.
- 🎨 **Editor de Pixel Art** — crea tus propios dibujos pixel por pixel y revive el trazo como animación.
- 🖍️ **Dibujos para Colorear** — ilustraciones estilo "número por color", vectoriales o pixel-grid.
- 🎁 **Cápsulas del Tiempo y Eventos Especiales** — contenido que se desbloquea por fecha, por temporada o por racha de uso.
- 💾 **Guardado a galería** — cualquier dibujo terminado se puede exportar como imagen (con o sin mensaje).
- ⚙️ **Ajustes** — 16 temas, tipografía, fondo dinámico con partículas, sonido y modo inmersivo.

## 🗂️ Categorías disponibles

| Emoji | Categoría | Contenido |
|---|---|---|
| 🌸 | **Flores** | Girasol, Ramo de flores, Rosa, Tulipán, Girasol Mejorado (racha de uso) |
| 🎭 | **Cartoons** | Corazón (cápsula San Valentín), Batman, Trofeo Inovatec, Harley Quinn |
| 🐾 | **Animales** | Tortuga, Perrito, Camaleón, Axolote, Gatito negro |
| 🌱 | **Primavera** | Cerezo en flor, Mariquita, Mariposa monarca |
| ❄️ | **Invierno** | Muñeco de nieve, Árbol de Navidad (cápsula), Copo de nieve (cascada infinita) |
| ⭐ | **Especial** | Carta animada (sobre → carta → recuerdos), Editor de Pixel Art, Pastel de Cumpleaños (con globos interactivos, cápsula) |
| 📷 | **Galería** | Recuerdos organizados por categoría (Personal, Inovatec, Programas, Especiales) |
| 🖍️ | **Colorear** | 16 ilustraciones (Ramen, Zorro, Creeper, Gatito, Árbol de Navidad, TNT, Spiderman, Batman, Girasol, Estrella, Kirby, Mario, Perri, Plipup...) |

## 🧱 Stack y tecnologías

| Tecnología | Uso en el proyecto |
|---|---|
| **Kotlin** | Lenguaje principal |
| **Jetpack Compose** | UI declarativa — toda la interfaz y los `Canvas` |
| **Canvas API** | Paths, curvas bézier, líneas, gradientes, point-in-polygon (colorear vectorial) |
| **Animatable / AnimatedVisibility** | Animaciones con control preciso (0f → 1f por elemento) |
| **Navigation Compose** | `NavHost` único (`AppNavigation.kt`) + objeto `Routes` |
| **DataStore Preferences** | Tema, tipografía, fondo dinámico, sonido, sistema y racha de uso |
| **Room** | Editor de Pixel Art (dibujos + historial de trazos) y progreso de Dibujos para Colorear, con migraciones explícitas |
| **ViewModel (MVVM manual, sin Hilt)** | `HomeViewModel`, `SettingsViewModel`, `PixelArtViewModel`, `ColoringViewModel`, `AppUsageViewModel` |
| **StateFlow / Flow** | Estado reactivo entre ViewModel y composables (`flatMapLatest` para combinaciones de flows) |
| **mutableStateOf reactivo** | `AppColors` — el tema cambia toda la app sin refactor |
| **SoundPool** | `SoundManager` — sonidos de interacción con anti-doble-tap |
| **Coil** | Carga de imágenes |
| **KSP** | Anotaciones de Room |

### Versiones clave

- Kotlin `2.2.10` · Compose BOM `2026.02.01`
- Room `2.8.4` · KSP `2.0.21-1.0.28`
- Gradle `9.3.1` · JDK `21` (vía toolchain) · minSdk `26` · targetSdk `35`

## 🏗️ Arquitectura

MVVM con **DI manual** (sin Hilt), organizado en tres capas:

| Capa | Paquete | Responsabilidad |
|---|---|---|
| **Presentation** | `presentation/` | ViewModels + UiState. Sin lógica de Android salvo `AndroidViewModel` |
| **Data** | `data/` | DataStore, catálogos estáticos, entidades de Room, repositorios |
| **UI** | `ui/` + `drawings/` | Composables y pantallas. Solo leen estado, sin lógica de negocio |

Puntos importantes del diseño:

- **Navegación**: un único `AppNavigation.kt` con `NavHost` + objeto `Routes`, con "gates" defensivos que interceptan la navegación a un `drawingId` bloqueado (por cápsula o por racha) sin importar por dónde se llegue.
- **Tema reactivo**: `AppColors` usa `mutableStateOf` internamente, dividido en grupos (`BackgroundGroup`, `PrimaryGroup`, `SecondaryGroup`, `TextGroup`, `CategoriesGroup`) para acotar qué composables se recomponen.
- **CompositionLocals**: `LocalAppColors`, `LocalBackgroundConfig`, `LocalAppFont`, `LocalMessageStyle` y `LocalUiTransparency` se proveen una sola vez en `AppNavigation`, evitando duplicados que rompan la reactividad.
- **`MaterialTheme` anidado**: se coloca dentro de `AppNavigation` (después del `CompositionLocalProvider`) para que la tipografía esté disponible antes de aplicar el tema.
- **`AppLoadingScreen`**: pantalla de splash animada por etapas que espera tanto a `themeReady` (DataStore) como a `loadingAnimationFinished`, evitando el flash de tema por defecto.
- **ViewModels compartidos**: `SettingsViewModel`, `PixelArtViewModel`, `AppUsageViewModel` y `ColoringViewModel` se instancian una sola vez en `AppNavigation` y se pasan a cada pantalla — nunca se crean instancias nuevas con `viewModel()` dentro de una screen hija.

## 📁 Estructura de carpetas

```
com.example.trazoatrazo/
├── data/
│   ├── DrawingsData.kt              ← Catálogo centralizado de dibujos animados
│   ├── MemoriesData.kt              ← Recuerdos de la galería
│   ├── CapsulesData.kt              ← Catálogo de Cápsulas del Tiempo
│   ├── SpecialEventsData.kt         ← Catálogo de Eventos Especiales (recurrentes)
│   ├── ThemePreferences.kt          ← DataStore: tema
│   ├── FontPreferences.kt           ← DataStore: tipografía y estilo de mensajes
│   ├── BackgroundPreferences.kt     ← DataStore: partículas / fondo dinámico
│   ├── SoundPreferences.kt          ← DataStore: sonido
│   ├── SystemPreferences.kt         ← DataStore: modo inmersivo / transparencia
│   ├── AppUsagePreferences.kt       ← DataStore: racha de días abiertos + notificados
│   ├── PixelArtworkPreferences.kt   ← DataStore legado del pixel art (pre-Room)
│   └── local/                       ← Room: entities, dao, repository (pixel art + colorear)
├── domain/
│   ├── model/                       ← Memory, TimeCapsule, SpecialEvent, UnlockRequirement,
│   │                                   ColoringDrawing, ColoringRegion, ColoringPalette, ColoringProgress
│   └── data/ColoringCatalog.kt      ← Catálogo estático de dibujos para colorear
├── navigation/
│   ├── AppNavigation.kt             ← NavHost principal (única fuente de verdad)
│   └── Routes.kt                    ← Constantes de rutas e IDs
├── presentation/
│   ├── home/                        ← HomeScreen + HomeViewModel
│   ├── settings/                    ← SettingsScreen + SettingsViewModel
│   ├── gallery/                     ← GalleryScreen (polaroid + overlay)
│   ├── pixeleditor/                 ← PixelArtViewModel, MyCreationsScreen, Replay
│   ├── coloring/                    ← ColoringViewModel, ColoringListScreen
│   ├── usage/                       ← AppUsageViewModel (racha de uso)
│   └── loading/                     ← AppLoadingScreen
├── ui/
│   ├── theme/                       ← AppColors, AppTheme (16), ThemeColorScheme, AppFonts, Type
│   ├── background/                  ← DynamicBackground, BackgroundConfig, partículas, grain, glow
│   └── components/                  ← DrawingButtons, DrawingCard, LockedCapsuleOverlay,
│                                        EventBanner, EventInfoBox, UnlockBanner, BackMenuButton
├── drawings/
│   ├── flowers/    GirasolScreen, FlowerScreen, RosaScreen, TulipanScreen, ImprovedSunflowerScreen
│   ├── shapes/     HeartScreen, BatmanScreen, TrofeoScreen, HarleyScreen
│   ├── animals/    TurtleScreen, PerritoScreen, CamaleonScreen, AxoloteScreen, CatBlackScreen
│   ├── spring/     CherryTreeScreen, MariquitaScreen, ButterflyScreen
│   ├── winter/     SnowmanScreen, ChristmasTreeScreen, SnowCop (Copo de nieve)
│   └── special/    EnvelopeScreen, LetterContentScreen, PixelEditorScreen,
│                    ColoringEditorScreen, BirthdayCake
├── audio/                           ← SoundManager (SoundPool), SoundEffects (clickWithSound)
└── utils/                           ← ColorUtils, DateProvider, CapsuleUtils, UnlockUtils,
                                        EventDetector, NotificationHelper, ImageUtils
```

## 🎨 Sistema de temas y personalización

La app soporta **16 temas visuales** (inspirados en Jujutsu Kaisen y variaciones estacionales/festivas: Azul Noche, Bosque, Ámbar, Crimson, Sakura Night, Primavera, Verano, Otoño, Invierno, San Valentín, Cyberpunk, Noche de Oro, Marea Oceánica, Rojo Suave, Naranja Suave, Galaxia Neón, Menta Espacial, Volcán), persistidos con DataStore y restaurados automáticamente al abrir la app.

### Cómo funciona la reactividad

```kotlin
// ui/theme/AppColors.kt
object AppColors {
    private var _background by mutableStateOf(toBackgroundGroup(jjkDarkScheme))
    // ... grupos: primary, secondary, text, categories
    fun applyTheme(theme: AppTheme) { /* actualiza todos los grupos */ }
    val Vacio: Color get() = _background.vacio   // ← lectura reactiva
}
```

Al leer `AppColors.Vacio` dentro de un Composable, Compose registra esa lectura como dependencia. Cuando `applyTheme()` cambia el grupo correspondiente, **todos** los composables que leen esa propiedad se recomponen automáticamente — sin tocar el resto de archivos.

### Fondo dinámico

Cada tema trae su propia configuración de partículas (`BackgroundConfig`), con **17 tipos** de partícula especial (`SpecialParticleType`): copo de nieve, pétalo, hoja, destello, rayo de sol, burbuja, estrella-contorno, gota de lluvia, luciérnaga, ascua, cristal, corazón, pixel/cuadrado, polvo brillante, onda, emoji personalizado, etc. Además de partículas, cada tema controla independientemente: estrellas, glow, grain, viñeta, aberración cromática, scanlines, kaleidoscopio y ondas — todo ajustable en Ajustes (activar/desactivar + intensidad) con reset al valor por defecto del tema.

### Personalización adicional

- **12 tipografías** (`AppFont`): Quicksand, Caveat, Nunito, Pacifico, Playfair, Bitcount, Bangers, Bebas Neue, Rowdies, Shadows Into Light, Uncial Antiqua, YuYu.
- **Estilos de mensaje** (`MessageStyle`): normal, negrita, cursiva, subrayado — para el mensaje de bienvenida del Home.
- **Modo inmersivo** y **transparencia de UI** ("modo cristal") configurables.

## 🖌️ Editor de Pixel Art

Editor completo persistido en Room:

- 8 herramientas: Lápiz, Espejo (simetría horizontal), Línea (Bresenham), Cuadrado, Círculo, Selección/mover, Relleno (BFS / flood fill), Sombreado, Borrador, Gotero.
- Zoom 1x–4x, pan con dos dedos, cuadrículas de 8×8, 16×16 y 32×32.
- Undo/redo (hasta 25 pasos), selector de color HSV personalizado.
- **Reproducción del trazo**: cada pincelada se guarda como `StrokeStep` en Room con timestamp, permitiendo reconstruir la animación exacta de cómo se dibujó (`PixelArtReplayScreen`, con velocidad lenta/normal/rápida y personalización del mensaje/fondo).
- Galería de creaciones (`MyCreationsScreen`) con miniaturas cacheadas como `ImageBitmap`, ordenamiento (recientes/antiguos/A-Z) y borrado con confirmación.
- Migraciones de Room explícitas (`MIGRATION_1_2`) para no perder dibujos guardados al agregar nuevas tablas.

## 🖍️ Dibujos para Colorear

Módulo tipo "colorea por números", con progreso persistido en Room:

- **Dos modos de render**: `VECTOR` (polígonos con detección point-in-polygon, ej. "Flor Simple") y `PIXEL_GRID` (cuadrícula uniforme definida como texto ASCII fila por fila, mucho más barata de renderizar y de diseñar).
- 16 dibujos en el catálogo: Flor Simple, Bowl de Ramen, Zorro, Árbol de Navidad, Creeper, Gatito Gris, Bloque TNT, Tótem, Spiderman, Batman, Girasol, Estrella, Kirby, Mario Bros, Perri, Plipup.
- Feedback visual inmediato (flash verde/rojo + shake en error), pista temporal que resalta las regiones del color activo, y toggle para mostrar/ocultar los números guía.
- Al completar: cálculo de estrellas (1–3) según precisión, tiempo transcurrido y diálogo de finalización.
- Desbloqueo combinable: por racha de uso (`UnlockRequirement`) y/o secuencial (`requiredPreviousId`, debe completarse un dibujo anterior primero).

## 🎁 Cápsulas del Tiempo, Eventos y Racha de uso

Tres sistemas de contenido dinámico, independientes pero complementarios:

- **Cápsulas del Tiempo** (`TimeCapsule`): un dibujo queda bloqueado hasta una fecha fija (Navidad, cumpleaños, aniversarios) y se desbloquea para siempre al llegar esa fecha. Se muestra con un candado animado (`LockedCapsuleOverlay`) y cuenta regresiva de días.
- **Eventos Especiales** (`SpecialEvent`): transforman temporalmente la app durante una "temporada" recurrente cada año (Año Nuevo, Navidad, Cumpleaños, Halloween, San Valentín, Independencia de México), sumando partículas propias, un banner (`EventBanner`) y, opcionalmente, un dibujo destacado en su categoría.
- **Racha de uso** (`UnlockRequirement` + `AppUsagePreferences`): algunos dibujos se desbloquean tras abrir la app un número de días *distintos* (no consecutivos de calendario). Se muestra un `UnlockBanner` la primera vez que se cruza el umbral.

Ambos sistemas de bloqueo (cápsula y racha) están soportados a nivel de `DrawingCard` y `AppNavigation` con "gates" defensivos que impiden llegar al dibujo real por cualquier ruta de navegación. Además hay notificaciones push locales (`NotificationHelper`) para eventos activos y desbloqueos nuevos.

## 🔊 Audio

- `SoundManager` (singleton sobre `SoundPool`) con 3 tipos de sonido: sistema (`SoundEffectConstants`), Minecraft Click y Teleport — todos configurables en Ajustes (activar/desactivar, volumen, tipo).
- `clickWithSound` (Modifier) y `soundClick` (composable helper) aplican un delay anti-doble-tap de 100ms antes de ejecutar la acción, usados en casi todos los botones interactivos de la app.

## 🚀 Puesta en marcha

```bash
git clone https://github.com/Erick73C/TrazoATrazo.git
cd TrazoATrazo
```

1. Abre el proyecto en **Android Studio** (versión reciente, con soporte para Kotlin 2.2.x).
2. Deja que Gradle sincronice (usa el wrapper incluido, Gradle 9.3.1 + JDK 21 vía toolchain).
3. Ejecuta sobre un emulador o dispositivo con **minSdk 26** / **targetSdk 35**.

No requiere claves de API ni configuración adicional — toda la persistencia es local (DataStore + Room).

## ➕ Cómo agregar un nuevo dibujo

| # | Paso | Qué hacer |
|---|---|---|
| 1 | **Crear el archivo** | `XxxScreen.kt` en el subpaquete de `drawings/` que corresponda |
| 2 | **Firma obligatoria** | `@Composable fun XxxScreen(onBack: () -> Unit)` |
| 3 | **Estado** | `var repetir by remember { mutableIntStateOf(0) }` + `Animatable`s necesarios |
| 4 | **`LaunchedEffect(repetir)`** | Toda la secuencia de animación va aquí — **nunca** usar `Unit` |
| 5 | **`DrawingButtons`** | Al final del `Box`: `DrawingButtons(visible=..., onRepeat={ repetir++ }, onBack=onBack)` |
| 6 | **`BackMenuButton`** | En `Alignment.TopStart` |
| 7 | **`Routes.kt`** | Agregar el `const val` en `object Drawings` |
| 8 | **`DrawingsData.kt`** | Agregar el `DrawingItem` en la categoría correcta del `drawingCatalog` (opcionalmente con `capsuleId` o `unlockRequirement`) |
| 9 | **`AppNavigation.kt`** | Agregar el `when(drawingId)` dentro de la categoría correspondiente |
| 10 | **Probar** | Compilar, navegar, verificar animación y botón "Repetir" |

## 🔁 Patrón estándar de animación

Todos los dibujos siguen el mismo patrón por etapas, sin excepciones:

```kotlin
var etapa   by remember { mutableIntStateOf(0) }
var repetir by remember { mutableIntStateOf(0) }
val partAnim = remember { Animatable(0f) }

LaunchedEffect(repetir) {   // ← SIEMPRE repetir, NUNCA Unit
    etapa = 0
    partAnim.snapTo(0f)                              // reset
    delay(300L)
    partAnim.animateTo(1f, tween(600, easing = EaseOutBack))
    etapa = 1
    // ... más partes ...
    etapa = N   // activa DrawingButtons
}
```

**Regla clave**: `LaunchedEffect(repetir)` — al incrementar `repetir++` en el botón "Repetir", la animación se reinicia por completo.

## 💡 Aprendizajes clave

- Un `LocalBackgroundConfig` duplicado entre paquetes causa un desajuste silencioso de DI — mantener una única fuente de verdad para cada `CompositionLocal`.
- `SettingsScreen` debe recibir el ViewModel compartido desde `AppNavigation`, no instanciar el suyo propio con `viewModel()`.
- Los `collect` anidados dentro de `init` de un ViewModel bloquean las actualizaciones reactivas — usar `flatMapLatest`.
- Restricción de orden de composición: `MaterialTheme` para tipografía debe ir dentro de `AppNavigation` (después del `CompositionLocalProvider`), no en `MainActivity`.
- `AwaitPointerEventScope` (con `@RestrictsSuspension`) requiere `rememberCoroutineScope().launch { scrollState.scrollBy(...) }` para hacer scroll dentro de un loop de gestos.
- Los nombres de recursos de Android no admiten caracteres especiales (ej. `ñ`).
- `drawWithCache` es preferible a `drawWithContent` para evitar recalcular geometría en cada frame.
- **Migraciones sobre fallback destructivo**: al extender `PixelArtDatabase` con nuevas tablas (ej. progreso de Colorear), siempre agregar una `Migration` explícita — `fallbackToDestructiveMigration()` borraría datos ya guardados del usuario.
- **Pixel grid de Colorear**: generar la cuadrícula automáticamente desde una imagen es poco confiable; el flujo preferido es definir el tamaño de grid y mapear celda por celda con `regionsFromGrid()`.
- Mantener clips de audio cortos (128kbps, 200–400ms) para no inflar el tamaño del APK.

## 🛣️ Roadmap

- 🔊 Terminar la integración de sonido en `SettingsScreen.kt` (UI) y `DrawingButtons.kt`.
- 🧩 App widget (pantalla de inicio).
- 🎁 Colección de figuras coleccionables (mecánica tipo "blind box"), reutilizando los dibujos ya animados en Canvas.
- 📅 Pantallas propias para las Cápsulas del Tiempo restantes (Año Nuevo, Reyes Magos, flores amarillas, Independencia MX, Día de Muertos, aniversario).
- 🖍️ Más dibujos en el catálogo de Colorear.
- Más ajustes de personalización (notificaciones, tamaño de texto).
- Nuevos dibujos en Animales y Flores.

---

*Trazo a Trazo — proyecto personal hecho con cariño, trazo a trazo.* ✏️
