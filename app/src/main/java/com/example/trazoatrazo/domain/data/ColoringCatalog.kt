package com.example.trazoatrazo.domain.data

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.trazoatrazo.domain.model.ColoringCategory
import com.example.trazoatrazo.domain.model.ColoringDrawing
import com.example.trazoatrazo.domain.model.ColoringPalette
import com.example.trazoatrazo.domain.model.ColoringPaletteColor
import com.example.trazoatrazo.domain.model.ColoringRegion
import com.example.trazoatrazo.domain.model.ColoringRenderMode

/**
 * Catálogo estático de dibujos para colorear — mismo patrón que
 * [drawingCatalog] o [memoriesList]: fuente única de verdad definida en
 * código, sin dependencia de Room ni de ningún ViewModel.
 *
 * Cada [ColoringDrawing.regions] usa coordenadas normalizadas (0f..1f) que
 * representan una fracción del ancho/alto del Canvas donde se dibuje —
 * ver comentario detallado en [ColoringRegion]. Esto permite diseñar el
 * dibujo una sola vez en "papel" (una cuadrícula lógica de 0 a 1) y que
 * escale correctamente a cualquier tamaño de pantalla.
 *
 * ── Cómo agregar un nuevo dibujo ──────────────────────────────────────────
 * 1. Definir su [ColoringPalette] con los colores y números que usará.
 * 2. Definir cada [ColoringRegion] con su `outline` (polígono cerrado) y el
 *    `correctColorNumber` que le corresponde.
 * 3. Agregar el [ColoringDrawing] a la lista [coloringCatalog].
 * 4. (Opcional) Definir [ColoringDrawing.unlockRequirement] o
 *    [ColoringDrawing.requiredPreviousId] si no debe estar disponible
 *    desde el inicio.
 */

// ── Dibujo 1: Flor Simple (FLOWERS) ────────────────────────────────────────
// Estructura: 4 pétalos + centro + tallo + 2 hojas = 8 regiones, 3 colores.
private val florSimplePalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(number = 1, color = Color(0xFFFF4569), label = "Rojo pétalos"),
        ColoringPaletteColor(number = 2, color = Color(0xFFFFD500), label = "Amarillo centro"),
        ColoringPaletteColor(number = 3, color = Color(0xFF4CAF50), label = "Verde tallo y hojas")
    )
)

private val florSimpleRegions = listOf(
    // Pétalo superior (redondeado)
    ColoringRegion(
        id = 0,
        correctColorNumber = 1,
        outline = listOf(
            Offset(0.444f, 0.394f),
            Offset(0.500f, 0.370f),
            Offset(0.556f, 0.394f),
            Offset(0.620f, 0.300f),
            Offset(0.650f, 0.200f),
            Offset(0.500f, 0.120f),
            Offset(0.350f, 0.200f),
            Offset(0.380f, 0.300f)
        )
    ),
    // Pétalo derecho (redondeado)
    ColoringRegion(
        id = 1,
        correctColorNumber = 1,
        outline = listOf(
            Offset(0.556f, 0.394f),
            Offset(0.580f, 0.450f),
            Offset(0.556f, 0.506f),
            Offset(0.650f, 0.580f),
            Offset(0.780f, 0.600f),
            Offset(0.850f, 0.450f),
            Offset(0.780f, 0.300f),
            Offset(0.650f, 0.320f)
        )
    ),
    // Pétalo inferior (redondeado)
    ColoringRegion(
        id = 2,
        correctColorNumber = 1,
        outline = listOf(
            Offset(0.556f, 0.506f),
            Offset(0.500f, 0.530f),
            Offset(0.444f, 0.506f),
            Offset(0.380f, 0.600f),
            Offset(0.350f, 0.700f),
            Offset(0.500f, 0.780f),
            Offset(0.650f, 0.700f),
            Offset(0.620f, 0.600f)
        )
    ),
    // Pétalo izquierdo (redondeado)
    ColoringRegion(
        id = 3,
        correctColorNumber = 1,
        outline = listOf(
            Offset(0.444f, 0.506f),
            Offset(0.420f, 0.450f),
            Offset(0.444f, 0.394f),
            Offset(0.350f, 0.320f),
            Offset(0.220f, 0.300f),
            Offset(0.150f, 0.450f),
            Offset(0.220f, 0.600f),
            Offset(0.350f, 0.580f)
        )
    ),
    // Centro de la flor
    ColoringRegion(
        id = 4,
        correctColorNumber = 2,
        outline = listOf(
            Offset(0.580f, 0.450f),
            Offset(0.556f, 0.506f),
            Offset(0.500f, 0.530f),
            Offset(0.444f, 0.506f),
            Offset(0.420f, 0.450f),
            Offset(0.444f, 0.394f),
            Offset(0.500f, 0.370f),
            Offset(0.556f, 0.394f)
        )
    ),
    // Tallo (más natural y largo)
    ColoringRegion(
        id = 5,
        correctColorNumber = 3,
        outline = listOf(
            Offset(0.485f, 0.530f),
            Offset(0.515f, 0.530f),
            Offset(0.515f, 0.950f),
            Offset(0.485f, 0.950f)
        )
    ),
    // Hoja izquierda (forma de gota)
    ColoringRegion(
        id = 6,
        correctColorNumber = 3,
        outline = listOf(
            Offset(0.485f, 0.750f),
            Offset(0.350f, 0.700f),
            Offset(0.200f, 0.780f),
            Offset(0.350f, 0.880f),
            Offset(0.485f, 0.820f)
        )
    ),
    // Hoja derecha (forma de gota)
    ColoringRegion(
        id = 7,
        correctColorNumber = 3,
        outline = listOf(
            Offset(0.515f, 0.650f),
            Offset(0.650f, 0.600f),
            Offset(0.800f, 0.680f),
            Offset(0.650f, 0.780f),
            Offset(0.515f, 0.720f)
        )
    )
)

private val florSimple = ColoringDrawing(
    id         = "flor_simple",
    title      = "Flor Sencilla",
    category   = ColoringCategory.FLOWERS,
    palette    = florSimplePalette,
    regions    = florSimpleRegions
)

// ── Catálogo completo ───────────────────────────────────────────────────────

/**
 * Parsea una lista de filas de dígitos ('0'..'9') en una lista de
 * [ColoringRegion] para dibujos en modo [ColoringRenderMode.PIXEL_GRID].
 *
 * '0' = celda vacía/transparente (no genera región — el usuario no la
 * colorea, el Canvas simplemente no dibuja nada ahí).
 * '1'..'9' = número de color de la paleta correspondiente a esa celda.
 *
 * Este enfoque data-driven evita declarar manualmente decenas/cientos de
 * `ColoringRegion(id=.., cellRow=.., cellCol=..)` — el diseño del pixel art
 * se edita directamente como texto, fila por fila, igual de legible que
 * el mapa de bits original.
 *
 * Cada fila DEBE tener exactamente el mismo largo (= `gridSize` del dibujo)
 * o las columnas quedarán desalineadas.
 */
private fun regionsFromGrid(rows: List<String>): List<ColoringRegion> {
    val regions = mutableListOf<ColoringRegion>()
    var nextId = 0
    rows.forEachIndexed { row, line ->
        line.forEachIndexed { col, char ->
            val number = char.digitToIntOrNull()
            if (number != null && number > 0) {
                regions.add(
                    ColoringRegion(
                        id                 = nextId++,
                        correctColorNumber = number,
                        cellRow            = row,
                        cellCol            = col
                    )
                )
            }
        }
    }
    return regions
}

// ── Dibujo 2: Bowl de Ramen (OBJECTS, PIXEL_GRID 16×16) ────────────────────
private val ramenPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(number = 1, color = Color(0xFF82CFEA), label = "Azul bowl"),
        ColoringPaletteColor(number = 2, color = Color(0xFF3C8DBC), label = "Azul borde/base"),
        ColoringPaletteColor(number = 3, color = Color(0xFFF6D861), label = "Amarillo fideos"),
        ColoringPaletteColor(number = 4, color = Color(0xFFFFF6E0), label = "Blanco huevo"),
        ColoringPaletteColor(number = 5, color = Color(0xFFFFB74D), label = "Naranja yema"),
        ColoringPaletteColor(number = 6, color = Color(0xFF66BB6A), label = "Verde cebollín"),
        ColoringPaletteColor(number = 7, color = Color(0xFFA0673B), label = "Café chashu/palillos"),
        ColoringPaletteColor(number = 8, color = Color(0xFFFFAFCB), label = "Rosa naruto"),
        ColoringPaletteColor(number = 9, color = Color(0xFF2E2E2E), label = "Negro carita")
    )
)

private val ramenGrid = listOf(
    "0000000000000000",
    "0000000000770000",
    "0004400000777000",
    "0005400000070000",
    "0000006006000000",
    "0033333383333300",
    "0022222222222200",
    "0211111111111120",
    "0211111111111120",
    "0211911111191120",
    "0211111111111120",
    "0211119999111120",
    "0021111111111200",
    "0002111111112000",
    "0000222222220000",
    "0000000000000000"
)

private val ramenBowl = ColoringDrawing(
    id           = "ramen_bowl",
    title        = "Bowl de Ramen",
    category     = ColoringCategory.OBJECTS,
    thumbnailEmoji = "🍜",
    palette      = ramenPalette,
    regions      = regionsFromGrid(ramenGrid),
    renderMode   = ColoringRenderMode.PIXEL_GRID,
    gridSize     = 16
)

// ── Dibujo 3: Zorro Cute (ANIMALS, PIXEL_GRID 20×20) ───────────────────────
private val foxPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(number = 1, color = Color(0xFF7CB342), label = "Verde fondo"),
        ColoringPaletteColor(number = 2, color = Color(0xFFF08D43), label = "Naranja zorro"),
        ColoringPaletteColor(number = 3, color = Color(0xFF2E2E2E), label = "Negro contorno"),
        ColoringPaletteColor(number = 4, color = Color(0xFFFFFFFF), label = "Blanco"),
        ColoringPaletteColor(number = 5, color = Color(0xFF7A5230), label = "Café orejas/patas")
    )
)

private val foxGrid = listOf(
    "11111111111111111111", // 0
    "11133311111113331111", // 1
    "11355531111135553111", // 2
    "11354533333335453111", // 3
    "13222222222222222311", // 4
    "13222222222222222311", // 5
    "13223322222223322311", // 6
    "13223322222223322311", // 7
    "13222222222222222311", // 8
    "11332224444222331111", // 9
    "11132244444422311111", // 10
    "11132244444422311111", // 11
    "11132244444422313311", // 12
    "11332244444422332231", // 13
    "13222244444422223223", // 14
    "13222244444422223443", // 15
    "13555544444455553443", // 16 (Patas café y barriga blanca)
    "11333333333333333311", // 17 (Base negra)
    "11111111111111111111", // 18
    "11111111111111111111"  // 19
)

private val cuteFox = ColoringDrawing(
    id           = "cute_fox",
    title        = "Zorro",
    category     = ColoringCategory.ANIMALS,
    thumbnailEmoji = "🦊",
    palette      = foxPalette,
    regions      = regionsFromGrid(foxGrid),
    renderMode   = ColoringRenderMode.PIXEL_GRID,
    gridSize     = 20
)

// ── Catálogo completo ───────────────────────────────────────────────────────
val coloringCatalog: List<ColoringDrawing> = listOf(
    florSimple,
    ramenBowl,
    cuteFox
    // Próximos dibujos se agregan aquí, uno por línea.
)

/** Índice por categoría — evita recorrer todo el catálogo por cada tab de la UI. */
val coloringCatalogByCategory: Map<ColoringCategory, List<ColoringDrawing>> by lazy {
    coloringCatalog.groupBy { it.category }
}

/** Índice por id — usado por el ViewModel al cargar un dibujo específico y por [ColoringDrawing.requiredPreviousId]. */
val coloringCatalogById: Map<String, ColoringDrawing> by lazy {
    coloringCatalog.associateBy { it.id }
}
