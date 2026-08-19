package com.example.trazoatrazo.domain.model

import androidx.compose.runtime.Immutable

/**
 * Categorías disponibles para los dibujos de colorear.
 * Mismo patrón que [MemoryCategory] — enum con emoji/label listos para UI.
 */
enum class ColoringCategory(val label: String, val emoji: String) {
    FLOWERS("Flores",       "🌸"),
    ANIMALS("Animales",     "🐶"),
    NATURE("Naturaleza",    "🦋"),
    OBJECTS("Objetos",      "⭐"),
    SHAPES("Figuras",       "❤️"),
    CHARACTERS("Personajes","🎨")
}

/**
 * Forma en que se renderiza y detecta el toque en un [ColoringDrawing].
 *
 * [VECTOR]      Regiones con forma libre, definidas como polígonos
 *                ([ColoringRegion.outline]) — ideal para ilustraciones
 *                orgánicas como "Flor Simple". Detección de toque por
 *                point-in-polygon (ray casting).
 * [PIXEL_GRID]  Regiones como celdas de una cuadrícula uniforme
 *                ([ColoringRegion.cellRow]/[cellCol]) — ideal para
 *                dibujos estilo pixel art. Detección de toque trivial
 *                (división entera de la posición entre el tamaño de celda),
 *                mucho más barata que el point-in-polygon.
 */
enum class ColoringRenderMode {
    VECTOR,
    PIXEL_GRID
}

/**
 * Definición **estática** de un dibujo para colorear — vive en el catálogo
 * de código ([com.example.trazoatrazo.data.ColoringCatalog]), igual que
 * [com.example.trazoatrazo.domain.model.Memory] o
 * [com.example.trazoatrazo.domain.model.TimeCapsule].
 *
 * No contiene el progreso del usuario — eso vive por separado en
 * [ColoringProgress] (persistido en Room), para no mezclar el "diseño" del
 * dibujo (fijo, definido en código) con el "avance" del usuario (dinámico,
 * por dispositivo).
 *
 * [id]              Identificador único y estable del dibujo (ej. "flor_simple").
 *                    Se usa como clave foránea en Room — nunca debe cambiar
 *                    una vez publicado, o se pierde el progreso guardado.
 * [title]           Nombre visible del dibujo (ej. "Flor del Campo").
 * [category]        Categoría a la que pertenece, ver [ColoringCategory].
 * [thumbnailEmoji]  Emoji usado como miniatura en la lista mientras no haya
 *                    imagen de vista previa generada.
 * [palette]         Paleta de colores propia de este dibujo.
 * [regions]         Lista de regiones/zonas que componen la ilustración.
 * [renderMode]      Ver [ColoringRenderMode]. Determina cómo el Canvas del
 *                    editor dibuja [regions] y cómo interpreta los toques.
 * [gridWidth]       Ancho de la cuadrícula (columnas) — solo relevante cuando
 *                    [renderMode] es [ColoringRenderMode.PIXEL_GRID].
 * [gridHeight]      Alto de la cuadrícula (filas) — solo relevante cuando
 *                    [renderMode] es [ColoringRenderMode.PIXEL_GRID].
 * [unlockRequirement] Reutiliza el mismo modelo que los dibujos animados
 *                    ([UnlockRequirement]) para desbloqueo por racha de uso.
 *                    Null = siempre disponible.
 * [requiredPreviousId] Alternativa de desbloqueo secuencial: id de OTRO
 *                    [ColoringDrawing] que debe completarse primero. Null =
 *                    no depende de ningún dibujo anterior. Puede combinarse
 *                    con [unlockRequirement] (ambos deben cumplirse).
 */
@Immutable
data class ColoringDrawing(
    val id:                  String,
    val title:               String,
    val category:            ColoringCategory,
    val thumbnailEmoji:      String = category.emoji,
    val palette:             ColoringPalette,
    val regions:             List<ColoringRegion>,
    val renderMode:          ColoringRenderMode = ColoringRenderMode.VECTOR,
    val gridWidth:           Int = 0,
    val gridHeight:          Int = 0,
    val unlockRequirement:   UnlockRequirement? = null,
    val requiredPreviousId:  String? = null
) {
    /** Total de regiones que el usuario debe colorear para completar el dibujo. */
    val totalRegions: Int get() = regions.size
}