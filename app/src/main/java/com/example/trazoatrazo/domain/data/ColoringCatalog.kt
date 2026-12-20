package com.example.trazoatrazo.domain.data

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.trazoatrazo.domain.model.ColoringCategory
import com.example.trazoatrazo.domain.model.ColoringDrawing
import com.example.trazoatrazo.domain.model.ColoringPalette
import com.example.trazoatrazo.domain.model.ColoringPaletteColor
import com.example.trazoatrazo.domain.model.ColoringRegion
import com.example.trazoatrazo.domain.model.ColoringRenderMode



/** Ajusta gridWidth/gridHeight al contenido real y recorta márgenes vacíos.
 *  Los ids de región no cambian, así que el progreso guardado sigue válido. */
private fun ColoringDrawing.autoFitGrid(): ColoringDrawing {
    if (renderMode != ColoringRenderMode.PIXEL_GRID || regions.isEmpty()) return this
    val minR = regions.minOf { it.cellRow }
    val maxR = regions.maxOf { it.cellRow }
    val minC = regions.minOf { it.cellCol }
    val maxC = regions.maxOf { it.cellCol }
    return copy(
        regions    = regions.map { it.copy(cellRow = it.cellRow - minR, cellCol = it.cellCol - minC) },
        gridWidth  = maxC - minC + 1,
        gridHeight = maxR - minR + 1
    )
}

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
    gridWidth    = 16,
    gridHeight   = 16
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
    "13222222332222222311", // 8
    "11332224334222331111", // 9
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
    gridWidth    = 20,
    gridHeight   = 20
)

// ── Dibujo 4: Árbol de Navidad (NATURE, PIXEL_GRID 16×16) ──────────────────
private val christmasTreePalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(number = 1, color = Color(0xFFFFC107), label = "Amarillo estrella"),
        ColoringPaletteColor(number = 2, color = Color(0xFF2E7D32), label = "Verde árbol"),
        ColoringPaletteColor(number = 3, color = Color(0xFFD32F2F), label = "Rojo adorno"),
        ColoringPaletteColor(number = 4, color = Color(0xFF1976D2), label = "Azul adorno"),
        ColoringPaletteColor(number = 5, color = Color(0xFF5D4037), label = "Café tronco"),
        ColoringPaletteColor(number = 6, color = Color(0xFFFF9800), label = "Naranja adorno")
    )
)

private val christmasTreeGrid = listOf(
    "0000000000000000",
    "0000000010000000",
    "0000000111000000",
    "0000000010000000",
    "0000000020000000",
    "0000000222000000",
    "0000002223200000",
    "0000022222220000",
    "0000226222222000",
    "0002222232222200",
    "0022422222222220",
    "0222222226224222",
    "2223222222222222",
    "0000005555000000",
    "0000005555000000",
    "0000000000000000"
)

private val christmasTree = ColoringDrawing(
    id           = "christmas_tree",
    title        = "Árbol de Navidad",
    category     = ColoringCategory.NATURE,
    thumbnailEmoji = "🎄",
    palette      = christmasTreePalette,
    regions      = regionsFromGrid(christmasTreeGrid),
    renderMode   = ColoringRenderMode.PIXEL_GRID,
    gridWidth    = 16,
    gridHeight   = 16
)

// ── Dibujo 5: Creeper (CHARACTERS, PIXEL_GRID 14×14) ───────────────────────
private val creeperPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(number = 1, color = Color(0xFF4CAF50), label = "Verde oscuro"),
        ColoringPaletteColor(number = 2, color = Color(0xFF8BC34A), label = "Verde claro"),
        ColoringPaletteColor(number = 3, color = Color(0xFF000000), label = "Negro")
    )
)

private val creeperGrid = listOf(
    "000000000000000",
    "000000000000000",
    "000000000000000",
    "000112111211000",
    "000111222111000",
    "000133113311000",
    "000233213311000",
    "000111331111000",
    "000113333111000",
    "000213333112000",
    "000123113211000",
    "000000000000000",
    "000000000000000",
    "00000000000000"
)

private val creeperFace = ColoringDrawing(
    id           = "creeper_face",
    title        = "Creeper",
    category     = ColoringCategory.CHARACTERS,
    thumbnailEmoji = "👾",
    palette      = creeperPalette,
    regions      = regionsFromGrid(creeperGrid),
    renderMode   = ColoringRenderMode.PIXEL_GRID,
    gridWidth    = 12,
    gridHeight   = 14
)

// ── Dibujo 6: Gatito Gris (ANIMALS, PIXEL_GRID 20×20) ──────────────────────
private val catPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(number = 1, color = Color(0xFF2E2E2E), label = "Negro contorno"),
        ColoringPaletteColor(number = 2, color = Color(0xFF9E9E9E), label = "Gris cuerpo"),
        ColoringPaletteColor(number = 3, color = Color(0xFFFFAB91), label = "Rosa mejillas")
    )
)

private val catGrid = listOf(
    "00000000000000000000000",
    "00000001111100000000000",
    "00000012222111000000000",
    "00000011222222110000000",
    "00000012222222221000000",
    "00000122222222222110000",
    "00000122112222222221000",
    "00001233112222222222100",
    "00011133222122112222100",
    "00001222222222112211000",
    "00011222222222233210000",
    "00000121112111233110000",
    "00000012221222122211000",
    "00000122221222122100000",
    "00000122112112211001000",
    "00001222122212210012100",
    "00001222222222221012100",
    "00001222222222221012100",
    "00000122222222221121000",
    "00000122222222221210000",
    "00000012221122211100000",
    "00000001110011110000000"
)

private val cuteCat = ColoringDrawing(
    id           = "cute_cat",
    title        = "Gatito Gris",
    category     = ColoringCategory.ANIMALS,
    thumbnailEmoji = "🐱",
    palette      = catPalette,
    regions      = regionsFromGrid(catGrid),
    renderMode   = ColoringRenderMode.PIXEL_GRID,
    gridWidth    = 23,
    gridHeight   = 22
)

// ── Dibujo 7: Bloque TNT (OBJECTS, PIXEL_GRID 16×16) ───────────────────────
private val tntPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(number = 1, color = Color(0xFFE53935), label = "Rojo TNT"),
        ColoringPaletteColor(number = 2, color = Color(0xFFC62828), label = "Rojo oscuro"),
        ColoringPaletteColor(number = 3, color = Color(0xFFFFFFFF), label = "Blanco banda"),
        ColoringPaletteColor(number = 4, color = Color(0xFF2E2E2E), label = "Negro letras")
    )
)

private val tntGrid = listOf(
    "0000000000000000",
    "0000000000000000",
    "0011221122112200",
    "0011221122112200",
    "0011221122112200",
    "0011221122112200",
    "0034443434344430",
    "0033433444334330",
    "0033433444334330",
    "0033433434334330",
    "0011221122112200",
    "0011221122112200",
    "0011221122112200",
    "0011221122112200",
    "0000000000000000",
    "0000000000000000"
)

private val tntBlock = ColoringDrawing(
    id           = "tnt_block",
    title        = "Bloque TNT",
    category     = ColoringCategory.OBJECTS,
    thumbnailEmoji = "🧨",
    palette      = tntPalette,
    regions      = regionsFromGrid(tntGrid),
    renderMode   = ColoringRenderMode.PIXEL_GRID,
    gridWidth    = 16,
    gridHeight   = 16
)
//Dibujo 8
private val steckPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(
            number = 1,
            color = Color(0xFFB84300),
            label = "Café contorno"
        ),
        ColoringPaletteColor(
            number = 2,
            color = Color(0xFFFFE66B),
            label = "Amarillo cuerpo"
        ),
        ColoringPaletteColor(
            number = 3,
            color = Color(0xFFE99417),
            label = "Naranja detalles"
        ),
        ColoringPaletteColor(
            number = 4,
            color = Color(0xFF00E85B),
            label = "Verde detalles"
        )
    )
)

private val steckGrid = listOf(
    "000001111110000",
    "000012222221000",
    "000012002221000",
    "000013322331000",
    "000010433041000",
    "000014402441000",
    "000013322331000",
    "111113322311111",
    "012312333331331",
    "001112022231110",
    "000012333331000",
    "000011111111000",
    "000001333310000",
    "000001333310000",
    "000000111100000"
)

private val steck = ColoringDrawing(
    id           = "steck",
    title        = "Totem de la inmortalidad",
    category     = ColoringCategory.OBJECTS,
    thumbnailEmoji = "⭐",
    palette      = steckPalette,
    regions      = regionsFromGrid(steckGrid),
    renderMode   = ColoringRenderMode.PIXEL_GRID,
    gridWidth    = 15,
    gridHeight   = 15
)

//Dibujo 9 spiderman

private val spiderPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(
            number = 1,
            color = Color(0xFFC22B2A),
            label = "Rojo cuerpo"
        ),
        ColoringPaletteColor(
            number = 2,
            color = Color(0xFF000000),
            label = "Negro contorno"
        ),
        ColoringPaletteColor(
            number = 3,
            color = Color(0xFF007EBE),
            label = "Azul detalles"
        ),
        ColoringPaletteColor(
            number = 4,
            color = Color(0xFFE5EBF4),
            label = "Gris claro detalles"
        )
    )
)

private val spiderGrid = listOf(
    "00000000000000000000",
    "00000000214120000000",
    "00000002114112000000",
    "00000021114111200000",
    "00000233124213320000",
    "00002333234323332000",
    "00023332234322333200",
    "00023321124211233200",
    "00002211121211122000",
    "00002113211123112000",
    "00002132112112312000",
    "00002111111111112000",
    "00000211222221120000",
    "00000022111112200000",
    "00000211111111120000",
    "00002111111111112000",
    "00002112211122112000",
    "00021120021200211200",
    "00021200021200021200",
    "00021200211120021200",
    "00021202111112021200",
    "00021221111111221200",
    "00002111111111112000",
    "00002111111111112000",
    "00000211111111120000",
    "00000022111112200000",
    "00000000222220000000"
)

private val spiderman = ColoringDrawing(
    id           = "spider",
    title        = "Spiderman",
    category     = ColoringCategory.CHARACTERS,
    thumbnailEmoji = "🕷️",
    palette      = spiderPalette,
    regions      = regionsFromGrid(spiderGrid),
    renderMode   = ColoringRenderMode.PIXEL_GRID,
    gridWidth    = 21,
    gridHeight   = 28
)

//10 batman
private val batmanPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(
            number = 1,
            color = Color(0xFF000000),
            label = "Negro contorno"
        ),
        ColoringPaletteColor(
            number = 2,
            color = Color(0xFF253445),
            label = "Azul oscuro cuerpo"
        ),
        ColoringPaletteColor(
            number = 3,
            color = Color(0xFFE6C4A4),
            label = "Beige interior"
        ),
        ColoringPaletteColor(
            number = 4,
            color = Color(0xFFA29A9C),
            label = "Gris detalles"
        ),
        ColoringPaletteColor(
            number = 5,
            color = Color(0xFFF3D447),
            label = "Amarillo detalle"
        )
    )
)

private val batmanGrid = listOf(
    "0000000000000000",
    "0011000000000110",
    "0012100000001210",
    "0012111111111210",
    "0012122222221210",
    "0012222222222210",
    "0012222222222210",
    "0122222222222221",
    "0122222222222221",
    "0122000220000221",
    "0122200220002221",
    "0121111111111121",
    "0011333333333110",
    "0001333333333100",
    "0000133333331000",
    "0001411111114100",
    "0014444444444410",
    "0144141444141441",
    "0122144111441221",
    "0111144414441111",
    "0122155555551221",
    "0122122222221221",
    "0111144114441111",
    "0000122112221000",
    "0000111111111000"
)



private val batman = ColoringDrawing(
    id           = "batman",
    title        = "batman",
    category     = ColoringCategory.CHARACTERS,
    thumbnailEmoji = "🦇",
    palette      = batmanPalette,
    regions      = regionsFromGrid(batmanGrid),
    renderMode   = ColoringRenderMode.PIXEL_GRID,
    gridWidth    = 16,
    gridHeight   = 25
)



//11 girasol

private val sunflowerPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(
            number = 1,
            color = Color(0xFF383838),
            label = "Gris oscuro contorno"
        ),
        ColoringPaletteColor(
            number = 2,
            color = Color(0xFFFCEA83),
            label = "Amarillo pétalos"
        ),
        ColoringPaletteColor(
            number = 3,
            color = Color(0xFFFFBF57),
            label = "Naranja detalles"
        ),
        ColoringPaletteColor(
            number = 4,
            color = Color(0xFF9B5B66),
            label = "Rosa pétalos"
        ),
        ColoringPaletteColor(
            number = 5,
            color = Color(0xFF663C43),
            label = "Vino centro"
        ),
        ColoringPaletteColor(
            number = 6,
            color = Color(0xFF7BB547),
            label = "Verde claro hojas"
        ),
        ColoringPaletteColor(
            number = 7,
            color = Color(0xFF3F8F29),
            label = "Verde oscuro hojas"
        ),
        ColoringPaletteColor(
            number = 8,
            color = Color(0xFFD9BFBA),
            label = "Rosa fondo"
        )
    )
)


private val sunflowerGrid = listOf(
    "8888888888888888888888888",
    "8888888888811188888888888",
    "8888888888122218888888888",
    "8888811181222231811188888",
    "8888122211222231122318888",
    "8881222221222231222231888",
    "8881222221222331222231888",
    "8881222222111112222231888",
    "8888122221444441223318888",
    "8881111214044415131111888",
    "8812222140044141512223188",
    "8122222140441455112222318",
    "8122222144414151512222318",
    "8122222144145515512222318",
    "8812222141415151513333188",
    "8881111215551555121111888",
    "8888122221515151222318888",
    "8881222223111112222231888",
    "8881222231222231222231888",
    "8881322231222231222231888",
    "8888133311222231133318888",
    "8888811181322331811188888",
    "8888888888133318888888888",
    "8888881118811188111888888",
    "8881116661816181666111888",
    "8881766166116116616771888",
    "8888177611616161167718888",
    "8888817777716177777188888",
    "8888881777116117771888888",
    "8888888111816181118888888",
    "8888888888881888888888888",
    "8888888888888888888888888"
)

private val sunflower = ColoringDrawing(
    id           = "sunflowe",
    title        = "Girasol",
    category     = ColoringCategory.FLOWERS,
    thumbnailEmoji = "🌻",
    palette      = sunflowerPalette,
    regions      = regionsFromGrid(sunflowerGrid),
    renderMode   = ColoringRenderMode.PIXEL_GRID,
    gridWidth    = 25,
    gridHeight   = 32
)

//12 estrella
private val startPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(
            number = 1,
            color = Color(0xFF2B2B2B),
            label = "Negro contorno"
        ),
        ColoringPaletteColor(
            number = 2,
            color = Color(0xFFFDD701),
            label = "Amarillo principal"
        ),
        ColoringPaletteColor(
            number = 3,
            color = Color(0xFFFFB323),
            label = "Naranja"
        ),
        ColoringPaletteColor(
            number = 4,
            color = Color(0xFFDD8102),
            label = "Naranja oscuro"
        )
    )
)


private val startGrid = listOf(
    "0000000000011100000000",
    "0000000001133310000000",
    "0000000013223100000000",
    "0000000132222310000000",
    "0000001322222231000000",
    "0000013222222231000000",
    "0000013222222223100000",
    "0111132222222222311110",
    "1322222222222222222231",
    "1422222201220122222241",
    "0143322211221122233410",
    "0014322211221122234100",
    "0001322241221422231000",
    "0001332222222222331000",
    "0001333222222223331000",
    "0001433322222233341000",
    "0001433333333333341000",
    "0000133444444443310000",
    "0000143411111143410000",
    "0000014100000014100000",
    "0000001000000001000000"
)


private val start = ColoringDrawing(
    id           = "star",
    title        = "Estrella",
    category     = ColoringCategory.OBJECTS,
    thumbnailEmoji = "⭐",
    palette      = startPalette,
    regions      = regionsFromGrid(startGrid),
    renderMode   = ColoringRenderMode.PIXEL_GRID,
    gridWidth    = 22,
    gridHeight   = 21
)

//13 KIRBYLuna

private val lunakirbyPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(
            number = 1,
            color = Color(0xFF2B2B2B),
            label = "Negro contorno"
        ),
        ColoringPaletteColor(
            number = 2,
            color = Color(0xFFFCD605),
            label = "Amarillo principal"
        ),
        ColoringPaletteColor(
            number = 3,
            color = Color(0xFFF19937),
            label = "Naranja"
        ),
        ColoringPaletteColor(
            number = 4,
            color = Color(0xFFF2BBE2),
            label = "Rosa claro"
        ),
        ColoringPaletteColor(
            number = 5,
            color = Color(0xFFFF67B4),
            label = "Rosa brillante"
        ),
        ColoringPaletteColor(
            number = 6,
            color = Color(0xFFC62143),
            label = "Rojo"
        ),
        ColoringPaletteColor(
            number = 7,
            color = Color(0xFF3E5BA9),
            label = "Azul"
        )
    )
)


private val lunakirbyGrid = listOf(
    "00000000000001111000000000",
    "00000000000001223110000000",
    "00000000000000122221100000",
    "00000000000111111122310000",
    "00000000011445511711221000",
    "00000011144444445177123100",
    "00000154411444444517712100",
    "00000154541444444517712310",
    "00000154444444444451001210",
    "00000154414411444451001210",
    "00011144444441444451777131",
    "00166154444544444451777121",
    "11166615444454444451770121",
    "12166611144444444511000121",
    "12216166614444444410001321",
    "13221166661441444417771221",
    "01222116666151544510712231",
    "01222221666111155170122231",
    "01322222111223311771322210",
    "00122222222222222111222310",
    "00132222222222221000122100",
    "00113222222222221000123100",
    "00001222222222221000121000",
    "00001322222222222111210000",
    "00000113222222222222100000",
    "00000001132222223311000000",
    "00000000011111111100000000"
)


private val lunaKirby = ColoringDrawing(
    id           = "lunaKirby",
    title        = "Kirby",
    category     = ColoringCategory.CHARACTERS,
    thumbnailEmoji = "🌛",
    palette      = lunakirbyPalette,
    regions      = regionsFromGrid(lunakirbyGrid),
    renderMode   = ColoringRenderMode.PIXEL_GRID,
    gridWidth    = 26,
    gridHeight   = 27
)


//Dibujo 13 Mario

private val marioPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(
            number = 1,
            color = Color(0xFF000000),
            label = "Negro contorno"
        ),
        ColoringPaletteColor(
            number = 2,
            color = Color(0xFFFA0003),
            label = "Rojo"
        ),
        ColoringPaletteColor(
            number = 3,
            color = Color(0xFF823C0A),
            label = "Marrón"
        ),
        ColoringPaletteColor(
            number = 4,
            color = Color(0xFFF7CCAD),
            label = "Piel"
        ),
        ColoringPaletteColor(
            number = 5,
            color = Color(0xFF4472C8),
            label = "Azul"
        ),
        ColoringPaletteColor(
            number = 6,
            color = Color(0xFFFFFF00),
            label = "Amarillo"
        )
    )
)

private val marioGrid = listOf(
    "000222220000",
    "002222222220",
    "003334414000",
    "034344414440",
    "034334441444",
    "003444411110",
    "000444444000",
    "002252252200",
    "022252252220",
    "222255552222",
    "442565565244",
    "444555555444",
    "445555555544",
    "005550055500",
    "033300003330",
    "333300003333"
)

private val MarioBross = ColoringDrawing(
    id = "MarioBross",
    title = "Mario bros",
    category = ColoringCategory.CHARACTERS,
    thumbnailEmoji = "👾",
    palette = marioPalette,
    regions = regionsFromGrid(marioGrid),
    renderMode = ColoringRenderMode.PIXEL_GRID,
    gridWidth = 12,
    gridHeight = 16
)

//14 Perri
private val perriPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(
            number = 1,
            color = Color(0xFF000000),
            label = "Negro contorno"
        ),
        ColoringPaletteColor(
            number = 2,
            color = Color(0xFF06998E),
            label = "Verde azulado cuerpo"
        ),
        ColoringPaletteColor(
            number = 3,
            color = Color(0xFFF9D461),
            label = "Amarillo naranja pico y patas"
        )
    )
)

private val perriGrid = listOf(
    "0000000000000000000000000000000",
    "0000000000000000000000110000000",
    "0000000000000000000001210000000",
    "0000000000000111111112211000000",
    "0000000001111222222222221100000",
    "0000000012222222222222222210000",
    "0000000122221111222222222210000",
    "0000000122111000122222221111100",
    "0000000122111110012222210111110",
    "0000000121101111001222210101110",
    "0000001221111111001222210011110",
    "0000001221011110012222221001100",
    "0000001222100000122212221111000",
    "0000001222211111222131111000000",
    "0000001222222222222333333100000",
    "0000001222222222223311111100000",
    "0000001222222222221331222100000",
    "0000001222222222222112222100000",
    "0000001222222222222222221100000",
    "0000001222222222222222221000000",
    "0000001222222222222222221000000",
    "0001111222222222222222221000000",
    "0013331222222222222222221000000",
    "0133331212122222222222221000000",
    "0133331122122222222222221000000",
    "0133331121222222222222221000000",
    "0133331111222222222222221000000",
    "0133331222222222222222221000000",
    "0013331222222222222222221000100",
    "0001333122222222222222222101310",
    "0000133122222222111222222213310",
    "0000013122222222133122222223310",
    "0000001112222222133111111111100",
    "0000000122222222213100000000000",
    "0000000011111111111000000000000",
    "0000000000000000000000000000000"
)

private val perri = ColoringDrawing(
    id = "Perri",
    title = "Perri",
    category = ColoringCategory.CHARACTERS,
    thumbnailEmoji = "🧐",
    palette = perriPalette,
    regions = regionsFromGrid(perriGrid),
    renderMode = ColoringRenderMode.PIXEL_GRID,
    gridWidth = 31,
    gridHeight = 36
)

//14 pilup

private val plipupPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(
            number = 1,
            color = Color(0xFF0C0C0E),
            label = "Negro contorno"
        ),
        ColoringPaletteColor(
            number = 2,
            color = Color(0xFF1B70CB),
            label = "Azul oscuro cabeza"
        ),
        ColoringPaletteColor(
            number = 3,
            color = Color(0xFF87D2EF),
            label = "Celeste cuerpo"
        ),
        ColoringPaletteColor(
            number = 4,
            color = Color(0xFFFDBF2C),
            label = "Amarillo pico y patas"
        ),
        ColoringPaletteColor(
            number = 5,
            color = Color(0xFFFEA024),
            label = "Naranja pico"
        )
    )
)

private val plipupGrid = listOf(
    "00000000000000000000",
    "00000001111110000000",
    "00000112222221100000",
    "00001222222222210000",
    "00012222222222221000",
    "00012002222220021000",
    "00010000222200001000",
    "00010010333301001000",
    "00010010344301001000",
    "00010000444400001000",
    "00001000055000010000",
    "00011120000002111000",
    "00133122222222133100",
    "00133311133111333100",
    "00011330033003311000",
    "00001330033003310000",
    "00001333333333310000",
    "00000133333333100000",
    "00001444111144410000",
    "00001111100111110000"
)


private val plipup = ColoringDrawing(
    id = "plipup",
    title = "plipup",
    category = ColoringCategory.ANIMALS,
    thumbnailEmoji = "🐧",
    palette = plipupPalette,
    regions = regionsFromGrid(plipupGrid),
    renderMode = ColoringRenderMode.PIXEL_GRID,
    gridWidth = 20,
    gridHeight = 20
)

//15 Gatito con fresa

private val catberriPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(
            number = 1,
            color = Color(0xFF000000),
            label = "Negro contorno"
        ),
        ColoringPaletteColor(
            number = 2,
            color = Color(0xFFDA5D5E),
            label = "Rojo cabello"
        ),
        ColoringPaletteColor(
            number = 3,
            color = Color(0xFF6AB36B),
            label = "Verde hojas"
        ),
        ColoringPaletteColor(
            number = 4,
            color = Color(0xFFEDCF50),
            label = "Amarillo semillas"
        ),
        ColoringPaletteColor(
            number = 5,
            color = Color(0xFFFFFFFF),
            label = "Blanco rostro"
        ),
        ColoringPaletteColor(
            number = 6,
            color = Color(0xFFF2B2CC),
            label = "Rosa mejillas"
        ),
        ColoringPaletteColor(
            number = 7,
            color = Color(0xFF858585),
            label = "Gris detalles"
        )
    )
)

private val catberriGrid = listOf(
    "000000000000110000000000",
    "000000000001331000000000",
    "000000000111331110000000",
    "000000001333333331000000",
    "000000011133333110000000",
    "000000122133133121100000",
    "000001242211211222210000",
    "000012222222222422421000",
    "000122222422222222222100",
    "000122422222422222222100",
    "001222222222222222222100",
    "001222211111112242224210",
    "001222157575751122222210",
    "012421557575755512422210",
    "012215555555555551222210",
    "012215555555555555122210",
    "012115555555555555112410",
    "014210115555555115122210",
    "012110115151515115112100",
    "001216655515155566122100",
    "000110555555555551211000",
    "000001155555555112100110",
    "000010515555551551101710",
    "000001515555555151110710",
    "000001555555555555170100",
    "000001555555555555171000",
    "000001051111111551110000",
    "000000110000000110000000"
)

private val catberri = ColoringDrawing(
    id = "catberri",
    title = "cat in strawberry ",
    category = ColoringCategory.ANIMALS,
    thumbnailEmoji = "🍓",
    palette = catberriPalette,
    regions = regionsFromGrid(catberriGrid),
    renderMode = ColoringRenderMode.PIXEL_GRID,
    gridWidth = 24,
    gridHeight = 28
)


//16 Rosa
private val rosePalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(
            number = 1,
            color = Color(0xFF121C1C),
            label = "Negro contorno"
        ),
        ColoringPaletteColor(
            number = 2,
            color = Color(0xFFCC3D2D),
            label = "Rojo pétalos"
        ),
        ColoringPaletteColor(
            number = 3,
            color = Color(0xFFA02F2D),
            label = "Rojo medio pétalos"
        ),
        ColoringPaletteColor(
            number = 4,
            color = Color(0xFF7C2122),
            label = "Rojo oscuro sombras"
        ),
        ColoringPaletteColor(
            number = 5,
            color = Color(0xFF400E0F),
            label = "Vino centro de rosa"
        ),
        ColoringPaletteColor(
            number = 6,
            color = Color(0xFF051203),
            label = "Verde oscuro contorno"
        ),
        ColoringPaletteColor(
            number = 7,
            color = Color(0xFF2E5D24),
            label = "Verde hojas y tallo"
        ),
        ColoringPaletteColor(
            number = 8,
            color = Color(0xFF658C2E),
            label = "Verde claro detalles"
        ),
        ColoringPaletteColor(
            number = 9,
            color = Color(0xFFF9F2EA),
            label = "Beige fondo"
        )
    )
)

private val roseGrid = listOf(
    "99999999991111199999999",
    "99999911112244411999999",
    "99991112222455555511999",
    "99991222225552225553199",
    "99991222245225525553319",
    "99111522245225225553319",
    "99124552245225555253319",
    "99124455245522222253319",
    "99124445224455525553199",
    "99912245522445555535319",
    "99996244555234453355319",
    "99996224445554455553319",
    "99996622444455435333319",
    "99999622244445555333699",
    "99999666222244533366699",
    "99999996652224666669999",
    "99999999666676619999999",
    "99999999996676699999999",
    "99666669999186999999999",
    "99677866699186966666699",
    "99667788869186968886699",
    "99966778886189668776999",
    "99996677886686688766999",
    "99999667778686887769999",
    "99999966666887776669999",
    "99999999996686666999999",
    "99999999999679999999999",
    "99999999999679999999999"
)

private val rose = ColoringDrawing(
    id = "rose",
    title = "Rosa",
    category = ColoringCategory.FLOWERS,
    thumbnailEmoji = "🌹",
    palette = rosePalette,
    regions = regionsFromGrid(roseGrid),
    renderMode = ColoringRenderMode.PIXEL_GRID,
    gridWidth = 23,
    gridHeight = 28
)

//17 Snoopy
private val SnoopyPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(
            number = 1,
            color = Color(0xFF211A95),
            label = "Azul oscuro contorno"
        ),
        ColoringPaletteColor(
            number = 2,
            color = Color(0xFFBBF4F7),
            label = "Celeste fondo"
        ),
        ColoringPaletteColor(
            number = 3,
            color = Color(0xFFFBE819),
            label = "Amarillo pétalos"
        ),
        ColoringPaletteColor(
            number = 4,
            color = Color(0xFF36D94A),
            label = "Verde hojas"
        ),
        ColoringPaletteColor(
            number = 5,
            color = Color(0xFFFFFFFF),
            label = "Blanco cuerpo"
        ),
        ColoringPaletteColor(
            number = 6,
            color = Color(0xFFFAA23A),
            label = "Naranja centro flor"
        )
    )
)

private val snoopyGrid = listOf(
    "2222222222222222222222221122222222",
    "2222222222222222222211213312112222",
    "2222222221111112222133163311331222",
    "2222222115555551122133363363331222",
    "2222222155555555512213363633363122",
    "2222111555555555512113111133633312",
    "2221555551555555551331666611333312",
    "2215555555155555151116663661331122",
    "2115555555555551115116366361612222",
    "2115555555555551115116366361331122",
    "2215555555555511115116636661333312",
    "2221555555555511115131666613633312",
    "2222115555555511155113111163311122",
    "2222211111551155551133363363331222",
    "2222211415551211115133113361331222",
    "2222144115151222141111213312112222",
    "2221411155151122144412221122222222",
    "2214155151551122214441222222222222",
    "2141211551551111221141222222222222",
    "2112221555115155122212222222222222",
    "2222111555555555122222222222222222",
    "2221555155111551222222222222222222",
    "2222155551215551222222222222222222",
    "2222211551215512222222222222222222",
    "2222222112221122222222222222222222"
)


private val snoopy = ColoringDrawing(
    id = "snoopy",
    title = "Snoopy",
    category = ColoringCategory.ANIMALS,
    thumbnailEmoji = "🐶",
    palette = SnoopyPalette,
    regions = regionsFromGrid(snoopyGrid),
    renderMode = ColoringRenderMode.PIXEL_GRID,
    gridWidth = 33,
    gridHeight = 25
)

//18 rana magica

private val magicFrogPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(
            number = 1,
            color = Color(0xFF304F33),
            label = "Verde oscuro contorno"
        ),
        ColoringPaletteColor(
            number = 2,
            color = Color(0xFFA13B9D),
            label = "Rosa oscuro pétalos"
        ),
        ColoringPaletteColor(
            number = 3,
            color = Color(0xFFFAB8E3),
            label = "Rosa claro detalles"
        ),
        ColoringPaletteColor(
            number = 4,
            color = Color(0xFF84BA51),
            label = "Verde medio hojas"
        ),
        ColoringPaletteColor(
            number = 5,
            color = Color(0xFFB6E88C),
            label = "Verde claro hojas"
        ),
        ColoringPaletteColor(
            number = 6,
            color = Color(0xFFFCE778),
            label = "Amarillo cuerpo"
        ),
        ColoringPaletteColor(
            number = 7,
            color = Color(0xFF79522E),
            label = "Café rama"
        ),
        ColoringPaletteColor(
            number = 8,
            color = Color(0xFFFCFBF6),
            label = "Blanco detalles"
        ),
        ColoringPaletteColor(
            number = 9,
            color = Color(0xFFFBF8D8),
            label = "Beige fondo"
        )
    )
)

private val magicFrogGrid = listOf(
    "99999999999229999999999999",
    "99999999992232999999999999",
    "99999999992223299999999999",
    "99999999922322299999999999",
    "99999999923332329999999999",
    "99999999222323332999999999",
    "99999999111122311199999999",
    "99999991555511144419999999",
    "99999915588554411441999999",
    "99999915811855444411199999",
    "99999915811855555555419999",
    "99999915588555555111119999",
    "99999245555555511666619999",
    "99992225155551166666619999",
    "99992225511116666666199999",
    "99922322555666666666199997",
    "99923332256666666661299979",
    "99222322222222222222219779",
    "99222222241666626661147799",
    "92232232445166262666144199",
    "22333222455516262666614199",
    "22232224455516666666611999",
    "22222244551166666666619999",
    "92322244556666666666619999",
    "99222244555666666666199999",
    "99992244555166666611199999",
    "99999914455511111144999999",
    "99999991445519914441999999"
)

private val magicFrog = ColoringDrawing(
    id = "magicFrog",
    title = "Rana magica ",
    category = ColoringCategory.ANIMALS,
    thumbnailEmoji = "🐸",
    palette = magicFrogPalette,
    regions = regionsFromGrid(magicFrogGrid),
    renderMode = ColoringRenderMode.PIXEL_GRID,
    gridWidth = 26,
    gridHeight = 29
)

//19 Princesa rana y el sapo
private val princessPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(
            number = 1,
            color = Color(0xFFF1F8AB),
            label = "Verde muy claro vestido"
        ),
        ColoringPaletteColor(
            number = 2,
            color = Color(0xFF684933),
            label = "Café cabello"
        ),
        ColoringPaletteColor(
            number = 3,
            color = Color(0xFF92B758),
            label = "Verde medio vestido"
        ),
        ColoringPaletteColor(
            number = 4,
            color = Color(0xFFE2A366),
            label = "Durazno piel"
        ),
        ColoringPaletteColor(
            number = 5,
            color = Color(0xFF608A37),
            label = "Verde oscuro sombras"
        ),
        ColoringPaletteColor(
            number = 6,
            color = Color(0xFF453529),
            label = "Café oscuro cabello"
        ),
        ColoringPaletteColor(
            number = 7,
            color = Color(0xFFFCE353),
            label = "Amarillo corona y adornos"
        ),
        ColoringPaletteColor(
            number = 8,
            color = Color(0xFFA66937),
            label = "Café claro detalles"
        ),
        ColoringPaletteColor(
            number = 9,
            color = Color(0xFFFFFFFF),
            label = "Blanco ojos y adornos"
        )
    )
)

private val princessGrid = listOf(
    "000000000000000000000000700700000000000",
    "000000000000000000000701701700700000000",
    "000000000000000000001777717700700000000",
    "000000000000000000007575777977000000000",
    "000000000000000006207775757177070000000",
    "000000000000000066626617767579170000000",
    "000000000000000662662266177517792660000",
    "000000000000002222226646621751666226000",
    "000000000000026446666466266176226222600",
    "000000000000024444444462226616622662660",
    "000000000000042244444462622671262262260",
    "000000000000444444444446266661626266226",
    "000000000006664444442444626261162626626",
    "000000000000696444444244622266166226266",
    "000000000004266444444424466626762662620",
    "000000000044964444444446462626162666266",
    "000000000444494444666444466266766226266",
    "000000000444444446696644462666762666620",
    "000000000444448449266644466266726662620",
    "000000000848444444929684462667626626200",
    "000000004484884444494444626667626622000",
    "000000004484488444444844224446266200000",
    "000000000448444444484444448846662200000",
    "000000000444844448444444448846262000000",
    "000000000044488484444848924462660000000",
    "000000000008448844444486666626000000000",
    "000000000004448844488844926600000000000",
    "000000000004448844488444400000000000000",
    "000000000084448944484444400000000000000",
    "000000000044448144489999970000000000000",
    "000000000044448544444444400000000000000",
    "000000000044448544444444530000000000000",
    "000000000444448544448444530000000000000",
    "000000000444448544448445357000000000000",
    "000000000444448544444443575550000000000",
    "000000000044445544444457753335500000000",
    "000000000004453554444575533333350000000",
    "000000000053333358445553393333335000000",
    "000000000533333575555535333333333500000",
    "000000005933335753335353333393333350000",
    "000000053933357753335335353333333350000",
    "000000533933575753333533533333339335000",
    "000005333335751573393533353333333333500",
    "000053933357511575999353335333333333500",
    "000053335775191575393353333333333333350",
    "000533557553993157333393333333933333350",
    "000555775193913957533999333333333333335",
    "005777559939913915753393333333333339335",
    "001555399139913995775333393333333399935",
    "005999399399939993575333999333333339335",
    "059993999399139993157533393333333333335",
    "059993999399139993915753333339333333335",
    "599939993999139993999575333399933333335",
    "599939993999139999399957553339333933335",
    "033599993999139999399915775533339993335",
    "005399993999139999139991557755333933355",
    "051399913999139999139999135577555555577",
    "005599913999139999113999911355777777775",
    "000059953999913999911399993111555555550",
    "000005535999913999991139999319511113150",
    "000000055599955999991333999935391155500",
    "000000000055531599995513599950599500000",
    "000000000000055055550055055500055000000"
)


private val princesaysapo = ColoringDrawing(
    id = "princessFrog",
    title = "La Princesa y el sapo",
    category = ColoringCategory.CHARACTERS,
    thumbnailEmoji = "👸🏽",
    palette = princessPalette,
    regions = regionsFromGrid(princessGrid),
    renderMode = ColoringRenderMode.PIXEL_GRID,
    gridWidth = 39,
    gridHeight = 64
)

//20 princesa y el sapo 2

private val princessPalette2 = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(
            number = 1,
            color = Color(0xFF30231F),
            label = "Café muy oscuro cabello"
        ),
        ColoringPaletteColor(
            number = 2,
            color = Color(0xFF956650),
            label = "Café piel y cabello"
        ),
        ColoringPaletteColor(
            number = 3,
            color = Color(0xFF535778),
            label = "Morado oscuro vestido"
        ),
        ColoringPaletteColor(
            number = 4,
            color = Color(0xFFA3ACC8),
            label = "Lila claro vestido"
        ),
        ColoringPaletteColor(
            number = 5,
            color = Color(0xFF687947),
            label = "Verde oliva detalles"
        ),
        ColoringPaletteColor(
            number = 6,
            color = Color(0xFF23513B),
            label = "Verde oscuro dragón"
        ),
        ColoringPaletteColor(
            number = 7,
            color = Color(0xFF698C8B),
            label = "Verde azulado ropa"
        ),
        ColoringPaletteColor(
            number = 8,
            color = Color(0xFF9FC1BC),
            label = "Turquesa claro detalles"
        ),
        ColoringPaletteColor(
            number = 9,
            color = Color(0xFFBB4872),
            label = "Rosa corazón"
        )
    )
)

private val princess2Grid = listOf(
    "000000000000000000000000000770000000000000000000000000000000000000000000",
    "000000000000000000000000000787000000000000000000000000000000000000000000",
    "000000000000000000000000000787000000000000000000000000000000000000000000",
    "000000000000000000000000000788700000000000000000000000000000000000000000",
    "000000000000000000000000000787870000000000000000000000000000000000000000",
    "000000000000000000000000000787770000000000000000000000000000000000000000",
    "000000000000000000000000000077787000000000000000000000009999000000000000",
    "000000000000000000000000000077077700000000000000000000099999900000000000",
    "000000000000000000000000000078707870000000000000000000999999990000000000",
    "000000000000000000000000000078778887000000000000000000999999999990000000",
    "000000000000000000000000000078778887111100000000000000999999999999000000",
    "000000000000000000000000007778788881111111000000000000999999999999900000",
    "000000000000000000000000078888788811111222111000000000099999999999900000",
    "000000000000000000000000178877788811222222222110000000099999999999900000",
    "000000000000000000000001117877888112222222222221000000009999999999000000",
    "000000000000000000000011117887888112222222222222100000000999999990000000",
    "000000000000000000000111111787888112222222222222210000000999000000000000",
    "000000000000000000001111111787888122222222222222210000000000000000000000",
    "000000000000000000001111111177888122222221112222221000000000000000000000",
    "000000000000000000011111111177888122222211222222221000000000000000000000",
    "000000000000000000011111111117881122222212222222221000000000000000000000",
    "000000000111110000011111111117881122222122222222221000000000000000000000",
    "000000001111111000111111111111781122222122222222221000000000000000000000",
    "000000011111111100111111111111171122222222221122221000000000000000000000",
    "000000111111111110111111111111111122222222222211221000000000000000000000",
    "000000111111111177111111111111111112222222222222122111000000000000000000",
    "000001111111111788111111111111111112222222222222211222100000666000000000",
    "000001111111117888111111111111111112222222222222212222100006555660000000",
    "000001111111117888111111115511111111222222222222122211211065555556000000",
    "000001111111117888111111155551111111222222222111222222222155505506000000",
    "000001111111117888111111555555111151222222211122222222212166515515600000",
    "000000111111111788811115555555511551222222222222222222211065556665560000",
    "000000111111111788811115555155555551211222222222222222222166555555660000",
    "000000011111111178811155551115555111111222222222222222221568665556860600",
    "000000001111111117881555551111111111111212222222222222221568886668606560",
    "000000000111111111771555511111111221211112222222222222221568888886666666",
    "000000000000011111111555111111112222211112222222222222221568888866656556",
    "000000000000011111111111111111112222221122222222222222217556888665566660",
    "000000000000011111110011111111112222222222222222222222178655666666600000",
    "000000000000001111100001111111111112212222222222222111078865665560000000",
    "000000000000000000000000111111111111112222222221111000778886555660000000",
    "000000000000000000000000000111111111112222111117777777788888666670000000",
    "000000000000000000000000000000001117777221000007888888888888888700000000",
    "000000000000000000000000000000000077888771011117888888888888887000000000",
    "000000000003333333000000000000001111111111122227888888877777770000000000",
    "000000003334444444333303000000112222222222222227888887706566560000000000",
    "000000034444444444444434337711122222222222222227888770006566560000000000",
    "000000344444444444444434437888811122222222211117877000006566560000000000",
    "000000344444444444333344388788888811111111100000700000006600660000000000",
    "000000344444444433777334388877888888888888700000000000065600656000000000",
    "000000034444443347773333388888777888888877700000000000065600655600000000",
    "000000034444437777733333338888888777777788700000000000065600655600000000",
    "000000034444377473333433338888888888888887000000000000065600066000000000",
    "000000003443777434334433343888888888888770000000000000065560000000000000",
    "000000033443773343434433334388888888887000000000000000065560000000000000",
    "000000344344334334344437334434888888870000000000000000006600000000000000",
    "000003444344443444344437343443888888700000000000000000000000000000000000",
    "000034444334434443444437734344338888330000000000000000000000000000000000",
    "000344443883344443443437734434443333430000000000000000000000000000000000",
    "000344443888344443443437773444444444300000000000000000000000000000000000",
    "003444443883434444334377777344444444300000000000000000000000000000000000",
    "003444438883443444444377777734444444300000000000000000000000000000000000",
    "034444438883444334444377777773344444300000000000000000000000000000000000",
    "034444438834444383443777777777433444300000000000000000000000000000000000",
    "344444438834444384337777777777844333000000000000000000000000000000000000",
    "344444348834444388887777777777888700000000000000000000000000000000000000",
    "344444388834444388887777777777888700000000000000000000000000000000000000",
    "344444388834444388887777777777888870000000000000000000000000000000000000",
    "444444388834444388887777777777888870000000000000000000000000000000000000",
    "444444388344444388887777777777888870000000000000000000000000000000000000",
    "334444388344444388887777777777888870000000000000000000000000000000000000",
    "033344388344444388888777777777888887000000000000000000000000000000000000",
    "007333388344444388888777777777788887000000000000000000000000000000000000",
    "007883388344444438888777777777788887000000000000000000000000000000000000",
    "007888888344444438888777777777788888700000000000000000000000000000000000",
    "007888888344444438888877777777788888700000000000000000000000000000000000",
    "007888888834444443888877777777788888870000000000000000000000000000000000",
    "007888888883333333888877777777788888870000000000000000000000000000000000",
    "000788888888788888888877777777778888887000000000000000000000000000000000",
    "000077777777888888888887777777778888888700000000000000000000000000000000",
    "000000000077888888888887777777778888887700000000000000000000000000000000",
    "000000000078888888888887777777778888777000000000000000000000000000000000",
    "000000000077888888888887770000077777000000000000000000000000000000000000",
    "000000000000777778888877000000000000000000000000000000000000000000000000",
    "000000000000000007777770000000000000000000000000000000000000000000000000"
)

private val princesaysapo2 = ColoringDrawing(
    id = "princessFrog2",
    title = "La Princesa y el sapo 2",
    category = ColoringCategory.CHARACTERS,
    thumbnailEmoji = "👸🏽",
    palette = princessPalette2,
    regions = regionsFromGrid(princess2Grid),
    renderMode = ColoringRenderMode.PIXEL_GRID,
    gridWidth = 72,
    gridHeight = 85,
)
//21 la sirenita

private val laSirenitaPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(
            number = 1,
            color = Color(0xFFD54940),
            label = "Rojo cabello"
        ),
        ColoringPaletteColor(
            number = 2,
            color = Color(0xFFE8B58A),
            label = "Durazno piel"
        ),
        ColoringPaletteColor(
            number = 3,
            color = Color(0xFF9C7E72),
            label = "Café oscuro cabello"
        ),
        ColoringPaletteColor(
            number = 4,
            color = Color(0xFF3D937E),
            label = "Verde turquesa vestido"
        ),
        ColoringPaletteColor(
            number = 5,
            color = Color(0xFF1B4F42),
            label = "Verde oscuro sombras"
        )
    )
)

private val laSirenitaGrid = listOf(
    "00000000000000000000000000000000211111111111200000000000000000000000000000",
    "00000000000000000000000000000000011111111111200000000000000000000000000000",
    "00000000000000000000000000000111111111111111111100000000000000000000000000",
    "00000000000000000000000000000111111111111111111100000000000000000000000000",
    "00000000000000000000000001111111111111111111111111110000000000000000000000",
    "00000000000000000000000001111111111111111111111111110000000000000000000000",
    "00000000000000000000311111111111111111111111111111111120000000000000000000",
    "00000000000000000020011111111111111111111111111111111120000000000000000000",
    "00000000000000000031111111111111111111111111111111111111000000000000000000",
    "00000000000000000031111111111111111111111111111111111111000000000000000000",
    "00000000000000003311111111111111111111111111111111111111110000000000000000",
    "00000000000000003111111111111111111111111111111111111111110000000000000000",
    "00000000000000011111111111111111111111111111111111111111111120000000000000",
    "00000000000000311111111111111111111111111111111111111111111100000000000000",
    "00000000000033111111111111111111111111111332231111111111111113200000000000",
    "00000000000031111111111111111111111111111322221111111111111111000000000000",
    "00000000000031111111111111111111111113322222222211111111111111133300000000",
    "00000000000031111111111111111111111113222222222211111111111111111120000000",
    "00000000002011111111111111111112222222222222222223111111111111111113000000",
    "00000000003111111111111111111113222322222222222222111111111111111111000000",
    "00000000003111111111111111111332222222222222222222111111111111111111000000",
    "00000000003111111111111111111222222222222222222222223111111111111111000000",
    "00000000003111111111111111113222222222222222222222223111111111111111000000",
    "00000000003111111111111111122222222222222222222223332211111111111111000000",
    "00000000003111111111111111322222222222222222222233332211111111111111000000",
    "00000000003111111111111111222222222222222222222222222222311111111111000000",
    "00000000003111111111111111322222222222222222222222222222311111111111000000",
    "00000000331111111111111111222220302222222222222222222222311111111120000000",
    "00000000111111111111111111322222332222222222222222222222311111111120000000",
    "00000031111111111111111111322322222222222222222222222222311111112000000000",
    "00000031111111111111111111322322222222222222222222222222311111112000000000",
    "00000031111111111111111111322222222222222222222222222222311111110000000000",
    "00000031111111111111111111322222222222222222222222222222311111112000000000",
    "00000001111111111111111112222222222222222222222222222222111111000000000000",
    "00000001111111111111111112222222222222222222222222222222111111000000000000",
    "00000000111111111111111112222222222222222222222222222230311111000000000000",
    "00000000111111111111111112222222222222222222222255333332311111000000000000",
    "00000000111111111111111112222222222222222222222220305052311111000000000000",
    "00000000111111111111111112222222222333222222222222222222311111200000000000",
    "00000001111111111111111112233332333352222222222222222222221111130000000000",
    "00000031111111111111111112222033333322222222222222222222221111112000000000",
    "00000311111111111111322212222233332222222222222222222222221111111300000000",
    "00002111111111111111322252222222222222222222222222222222221111111120000000",
    "00003111111111111112222222222222222222222222222222222222221111111113200000",
    "00003111111111111112222222222222222222222222223222222222221111111111000000",
    "00331111111111111112222222222222222222222222223222222222323111111111130000",
    "00311111111111111113222222222222222222222222222222222332222111111111110000",
    "00111111111111111111122222222222222222222222222222222223222111111111110000",
    "00111111111111111111132222222222222222222222222222222223222111111111110000",
    "33111111111111111111111111122222230223222222222222232222222111111111113300",
    "11111111111111111111111111122222323222322222222223222222222111111111111100",
    "11111111111111111111111111111232323222332222222222222222211111111111111100",
    "11111111111111111111111111111222223222222222222222222222311111111111111100",
    "11111111111111111111111111111222222222222222223222222221111111111111111100",
    "11111111111111111111111111111322222222222222232222222231111111111111111100",
    "11111111111111111111111111133332222222222222222222222531111111111111113000",
    "11111111111111111111111111122223222222222222332222232221111111111111112000",
    "00111111111111111111111133222222233222222222322222222222111111111111300000",
    "00111111111111111111111132222222222322222222232222222222111111111111300000",
    "00221111111111111111111122222222222222322222222222222322111111111120200000",
    "00003111111111111111111122222222222222222222232222222222111111111100000000",
    "00000011111111111111111122222222222222222222223222222232221111113320000000",
    "00000031111111111111111122222222222333222222232222222223221111110000000000",
    "00000231111111111111111122222222223003222222322222222223221111112000000000",
    "00002111111111111111111122222222230303222222232322222222221111110000000000",
    "00221111111111111111111122222222230032222222330022222222321111111300000000",
    "00311111111111111111111112222222230322222222330322222223231111111100000000",
    "22111111111111111111111112222222223022222222300022222222221111111113000000",
    "31111111111111111111111113222222222522222222330322222222221111111111200000",
    "31111111111111111111111113222222222222222222300022222222223311111111302000",
    "31111111111111111111111111122222222222222222330322222222222211111111212000",
    "11111111111111111111111111122222222222222222300032222222222231111111110000",
    "11111111111111111111111111132222222222222222333303222222222231111111112000",
    "11111111111111111111111111113222222222222222303000222222222231111111122000",
    "31111111111111111111111111111222222222222223350333022222222231111111112000",
    "00111111111111111111111111111222222222222220300000032222222231111111132000",
    "00111111111111111111111111111122222222222325030323032222222231111111000000",
    "00023111111111111111111111111122222222222222322222221322222311111102200000",
    "00003111111111111111111111111133222222222333222222231122222111111120000000",
    "00000011111111111111111115155533322222222232222222331133333111000000000000",
    "00000031111111111111111134044422232322222323222222211111111111000000000000",
    "00000000003311111111111130003003332222233222222222200311111122000000000000",
    "00000000000311111111111104040404032323232323222222340411111300000000000000",
    "22222220000011111111111144404000000432222222322233340011110023020202020022",
    "00000000000011111111111155440404040432222222222234400411110031000000000000",
    "00000000000011111111111554555554444440322222222204004411111103200000000000",
    "00000000311111111111114545555554040404032322222304044111111100000000000000",
    "00000000003311111111154444444445554444403222223044555111020200000000000000",
    "00000000000011111111154544454445555404043322230404551111000000000000000000",
    "00000000000311111115544444444444444545440022030445543111200000000000000000",
    "00000000000111111155454444444444444545540423240455554130000000000000000000",
    "00000000003111111154444444444444444444445533254544444430000000000000000000",
    "00000000003111111155454444444444444445454505554545454520000000000000000000",
    "00000000003111111154444444444444444444444444444444444430000000000000000000",
    "00000000003111111155454444444444444444444444444444445544000000000000000000",
    "00000000000211115544444444444444444444444444444444444544000000000000000000",
    "00000000000031115544444444454445444445444544444444444545000000000000000000",
    "00000000000002354444444444444444444444444444444444444444002000000000000000",
    "00000000000000054545454445454444444445444545444444444455440000000000000000",
    "00000000000000044444444444444444444444444444444444444444440000000000000000",
    "00000000000000054445444544454444444544444445444444444445450000000000000000"
)

private val lasirenita = ColoringDrawing(
    id = "LaSirenita",
    title = "La Sirenita",
    category = ColoringCategory.CHARACTERS,
    thumbnailEmoji = "🧜🏽‍♀️",
    palette = laSirenitaPalette,
    regions = regionsFromGrid(laSirenitaGrid),
    renderMode = ColoringRenderMode.PIXEL_GRID,
    gridWidth = 74,
    gridHeight = 101,
)

//22 princesa jazmin

private val jazminPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(
            number = 1,
            color = Color(0xFF080909),
            label = "Negro cabello y contorno"
        ),
        ColoringPaletteColor(
            number = 2,
            color = Color(0xFFD68F50),
            label = "Naranja piel"
        ),
        ColoringPaletteColor(
            number = 3,
            color = Color(0xFF99633F),
            label = "Café sombras cabello"
        ),
        ColoringPaletteColor(
            number = 4,
            color = Color(0xFF609A89),
            label = "Verde turquesa medio"
        ),
        ColoringPaletteColor(
            number = 5,
            color = Color(0xFF2D6B54),
            label = "Verde oscuro sombras"
        ),
        ColoringPaletteColor(
            number = 6,
            color = Color(0xFF9AC7BB),
            label = "Turquesa claro ropa"
        ),
        ColoringPaletteColor(
            number = 7,
            color = Color(0xFF595957),
            label = "Gris objeto y detalles"
        )
    )
)

private val jazminGrid = listOf(
    "140000000000000223000000000000000000000000",
    "444000004000001336614000000000000000000000",
    "044444000000111111666710000000000000000000",
    "044000042000111111116611000000000000000000",
    "004040400001111111114641100000000000000000",
    "000404000041111111114741110000000000000000",
    "002422200041111111114711111000000000000000",
    "023230000141133311117711111100000000000000",
    "022220000747722277722477777700000000000000",
    "022220000767222233022277777776000000000000",
    "022000000141132202222211111111000000000000",
    "022000000041232222222221111111000000000000",
    "022000000003233222222221111111000000000000",
    "022000000000222111222221111111000000000000",
    "022000000000221001222211111111000000000000",
    "022000000000222112232711111111000000000000",
    "022000000000232222322311111110000000000000",
    "022000000000000003222711111100000000000000",
    "022200000222200222222641111400000000000000",
    "022200006622222222222276644770000000000000",
    "032220225622222222222221111111160000000000",
    "032222222666222222322222111111140000000000",
    "003222223566623222222222211111147000000000",
    "003222235666632222222222221111147000000000",
    "000323305666566666222222221111147000000000",
    "000000005666566666662222221111140000000000",
    "000000000564666666662232221111140000000000",
    "000000000564666666666232226111400000000000",
    "000000000064464666666642266444000000011110",
    "000000000027444466464666666110000000111111",
    "000000000022224444404474444777700077777777",
    "000000000222222550014713222111147111110001",
    "000000000222222300014713222111147111100001",
    "000000050222223000014713222111147111001011",
    "000000550222223000014713222211147111000110",
    "000005650222000500017711222221147111000000",
    "000056665060555650014711122222147110000000",
    "000056666545666650014711112222247110000000",
    "000056666666666650007711111222227100000000",
    "000056666666666650000711111122227100000000",
    "000446666666666640000677777773222000000000",
    "000444464666666640000000777777022220000000",
    "000544456666666650000000000000002222222222",
    "000544566666666650000000000000000022222330",
    "000545666666666650000000000000000000202000",
    "000545666666666650000000000000000000000000",
    "000556666666666450000000000000000000000000",
    "000566666666666450000000000000000000000000",
    "000566666666664650000000000000000000000000",
    "000566666666646450000000000000000000000000",
    "000466666666664440000000000000000000000000",
    "000466666666664400000000000000000000000000",
    "000566666666444500000000000000000000000000",
    "005666666664445000000000000000000000000000",
    "005666666664445000000000000000000000000000",
    "005666666664450000000000000000000000000000",
    "005666666664450000000000000000000000000000",
    "005666666664500000000000000000000000000000",
    "005666666664500000000000000000000000000000",
    "005666666664500000000000000000000000000000",
    "005466666664550000000000000000000000000000",
    "004466666664640000000000000000000000000000",
    "000444666464666400000000000000000000000000",
    "000545444464446670000000000000000000000000",
    "000545444465446665000000000000000000000000",
    "000055444466466666500000000000000000000000",
    "000005544464666666500000000000000000000000",
    "000005454464666666650000000000000000000000",
    "000000554466666646650000000000000000000000",
    "000000545466666664644000000000000000000000",
    "000000545466466666464000000000000000000000",
    "000000545466666664444000000000000000000000",
    "000000444666666666666000000000000000000000",
    "000000444464466444446000000000000000000000",
    "000000544564444444450000000000000000000000",
    "000000544564444444450000000000000000000000",
    "000000054464444444526000000000000000000000",
    "000000005444444455322000000000000000000000",
    "000000000565555500322000000000000000000000",
    "000000000044444500022000000000000000000000",
    "000000000005455000022000000000000000000000",
    "000000000000733000000000000000000000000000",
    "000000000004222400046000000000000000000000",
    "000000006666222400666000000000000000000000",
    "000000004060000000000000000000000000000000"
)

private val PrincesaJazmin = ColoringDrawing(
    id = "jazmin",
    title = "Princesa jazmin",
    category = ColoringCategory.CHARACTERS,
    thumbnailEmoji = "️👑",
    palette = jazminPalette,
    regions = regionsFromGrid(jazminGrid),
    renderMode = ColoringRenderMode.PIXEL_GRID,
    gridWidth = 42,
    gridHeight = 85,
)

//23 Sailor moon

private val sailorPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(
            number = 1,
            color = Color(0xFF1B1816),
            label = "Negro contorno"
        ),
        ColoringPaletteColor(
            number = 2,
            color = Color(0xFFF7D835),
            label = "Amarillo cabello y detalles"
        ),
        ColoringPaletteColor(
            number = 3,
            color = Color(0xFF5BCDE3),
            label = "Azul turquesa alas"
        ),
        ColoringPaletteColor(
            number = 4,
            color = Color(0xFFD92333),
            label = "Rojo vestido"
        ),
        ColoringPaletteColor(
            number = 5,
            color = Color(0xFFF9D5CF),
            label = "Rosa claro piel"
        ),
        ColoringPaletteColor(
            number = 6,
            color = Color(0xFFF8E687),
            label = "Amarillo claro alas"
        ),
        ColoringPaletteColor(
            number = 7,
            color = Color(0xFF93D0A4),
            label = "Verde claro detalles"
        ),
        ColoringPaletteColor(
            number = 8,
            color = Color(0xFF0366B5),
            label = "Azul oscuro detalles"
        )
    )
)

private val sailorGrid = listOf(
    "000000000000000000000000000000000000000000",
    "000000000333000000000000000033300000000000",
    "000000033230011100001100000003633000000000",
    "000000366300122411112210000000366300000000",
    "000003663000120412221110000000036673000000",
    "000036630000122012222211000000003667700000",
    "000366300001111122222222100000000376730000",
    "003663000012112222222222210000000037673000",
    "003663000012122222222122210000000037673000",
    "003630000012122222221212210000000003773000",
    "036630000012121221212122210000000003766300",
    "036300000012122115111512100000000003766300",
    "366300000112212155108511000000000000376730",
    "366300000112211525508510000000000000376730",
    "366300000112210115555510000000000000376730",
    "366300000112210011555100000000000000376730",
    "366300000112210181111000000000000000376730",
    "366630001212211811818100000000000003766730",
    "366630001212218100111110000000000003766730",
    "366663001212211000014241101111110037666730",
    "036663001212210111014241551400010037666300",
    "036666301212210155111115511100100376666300",
    "003666631212210155100111115511003666673000",
    "003666663212210155100018155551036666673000",
    "003666666312210111100018155555166666673000",
    "000366666612210144111188155555516666730000",
    "000036666122100100188118155100001667700000",
    "000003666122133100188101111514444133000000",
    "000001366122111100011012221551144411000000",
    "000001233122145510010412554151614441700000",
    "000001221312211111011012551001301444110000",
    "000001221012216666116101111441000111111000",
    "000012210012216666666616661441000000000000",
    "000012210012213336666663331441000000000000",
    "000011100001110003333330001441000000000000",
    "000000000001210000000000001441000000000000",
    "000000000000700000000000000141000000000000",
    "000000000000000000000000000011000000000000",
    "000000000000000000000000000000000000000000"
)

private val SailorMoon = ColoringDrawing(
    id = "sailorMoon",
    title = "Sailor Moon",
    category = ColoringCategory.CHARACTERS,
    thumbnailEmoji = "️🌛",
    palette = sailorPalette,
    regions = regionsFromGrid(sailorGrid),
    renderMode = ColoringRenderMode.PIXEL_GRID,
    gridWidth = 45,
    gridHeight = 38,
)

//24 Batman2.0
private val batman2Palette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(
            number = 1,
            color = Color(0xFF032160),
            label = "Azul oscuro sombras"
        ),
        ColoringPaletteColor(
            number = 2,
            color = Color(0xFF0202CB),
            label = "Azul traje"
        ),
        ColoringPaletteColor(
            number = 3,
            color = Color(0xFFFFFFFF),
            label = "Blanco ojos"
        ),
        ColoringPaletteColor(
            number = 4,
            color = Color(0xFF858585),
            label = "Gris traje y emblema"
        ),
        ColoringPaletteColor(
            number = 5,
            color = Color(0xFFFFFF0E),
            label = "Amarillo cinturón y emblema"
        ),
        ColoringPaletteColor(
            number = 6,
            color = Color(0xFF020204),
            label = "Negro contorno"
        ),
        ColoringPaletteColor(
            number = 7,
            color = Color(0xFFFBCECE),
            label = "Rosa claro rostro"
        ),
        ColoringPaletteColor(
            number = 8,
            color = Color(0xFFF5B083),
            label = "Color piel"
        )
    )
)

private val bat2manGrid = listOf(
    "00000210000000000022000000",
    "00000211300000000322000000",
    "00000221222222211222000000",
    "00000222222222221122000000",
    "00000222222222221112000000",
    "00003222222222222112000000",
    "00666221111221111112000000",
    "00666211111111111112000000",
    "00666211111111111112000000",
    "00666211111111111112000000",
    "00656211111111111112000066",
    "00666211221111112212300365",
    "00656211112211221112666366",
    "00666211111212211112656366",
    "03656213331121133312666365",
    "63666211333121333112656366",
    "63656211111112111112666366",
    "63666277111112111772656666",
    "66656277777112777772666656",
    "56666278777888777872656666",
    "66656278777777777872666656",
    "56662227878888878712266666",
    "66222222787777787122222666",
    "22222222187787781122222222",
    "22222222128888821222222222",
    "22222222122221112222222222",
    "21221222222211222222122122",
    "21214422222211222224412123",
    "21144444222212222444441110",
    "01444444444444444444444100",
    "04444444455555554444444400",
    "04444445565656565544444400",
    "04444455665666566554444400",
    "04444456666666666654444400",
    "00444456666666666654444000",
    "00444455665666566554444000",
    "00044445565565565544440000",
    "00000444555555555444400000",
    "00000444444444444444400000"
)

private val batman2 = ColoringDrawing(
    id           = "batman2",
    title        = "Batman Serío",
    category     = ColoringCategory.CHARACTERS,
    thumbnailEmoji = "🦇",
    palette      = batman2Palette,
    regions      = regionsFromGrid(bat2manGrid),
    renderMode   = ColoringRenderMode.PIXEL_GRID,
    gridWidth    = 26,
    gridHeight   = 39
)
//26 flores y mariquitas

private val florconmariquitasPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(
            number = 1,
            color = Color(0xFF050505),
            label = "Negro contornos"
        ),
        ColoringPaletteColor(
            number = 2,
            color = Color(0xFF12469F),
            label = "Azul oscuro"
        ),
        ColoringPaletteColor(
            number = 3,
            color = Color(0xFFED1717),
            label = "Rojo enemigos"
        ),
        ColoringPaletteColor(
            number = 4,
            color = Color(0xFFF05A19),
            label = "Naranja caparazones"
        ),
        ColoringPaletteColor(
            number = 5,
            color = Color(0xFF484746),
            label = "Gris"
        ),
        ColoringPaletteColor(
            number = 6,
            color = Color(0xFFF4D83F),
            label = "Amarillo"
        ),
        ColoringPaletteColor(
            number = 7,
            color = Color(0xFF267C25),
            label = "Verde vegetación"
        ),
        ColoringPaletteColor(
            number = 8,
            color = Color(0xFF9CCED0),
            label = "Celeste fondo"
        )
    )
)

private val florconmariquitasGrid = listOf(
    "8888888888888888888888888888888888888888",
    "8888888888888888888888888888888888888888",
    "8880000888888888888888888111111888888888",
    "8800660888888888888888881144333188888888",
    "8806666088888888881188881354333318888888",
    "8806666888888888888818813114411331888888",
    "8800660888888888888818144344551331888888",
    "8880000888888222888811113444414333188888",
    "8888888888882000288155511344343333188888",
    "8888888888228000022055555145533113188888",
    "8888888888228000001555055133133133188888",
    "8888888111112000001555555133333331222228",
    "8888881431151100008111111111331188000002",
    "8888811153333150058282288811111880000002",
    "8888141153433431056666666112811008000082",
    "8888144435533511116666666668881800000028",
    "8881444431113155555666666662888000000288",
    "8211455433351555550166666666800000882888",
    "2011311333331550111166666666680082228888",
    "2001333331151551111166666666888888882288",
    "2008133333351115511666666611800000000022",
    "2208821111118211116666666151108000000008",
    "8822221128518666666666661551111100000000",
    "8882211000518566666666661111444410800008",
    "8820000801122226666666621114434441088882",
    "8200000808888882266666681144443113122228",
    "8200800002800088828222228144444113318888",
    "8200000888808000088888881111444333318888",
    "8200082208808000200800021131444333131888",
    "8828222208808888200800028133311333131888",
    "8882282808808882200000082133311333331888",
    "8888882000000028200000081813331333318888",
    "8888882200000028200000081181133331188881",
    "8888888208802288820000021188111118888811",
    "8888888822220088820008211112881188118811",
    "8188805555500088882222817118228881718118",
    "8118878888888888888888817118888817718178",
    "8817888888888878888888817718888777188178",
    "8817887788588778888888817718881777188888",
    "7881788158888708878888881711887771888888",
    "7881785115575788718888881718887171811888",
    "8718175111551188118888881718177118811888"
)

private val FlorYMariquitas= ColoringDrawing(
    id           = "florYMariquitas",
    title        = "Flor con mariquitas",
    category     = ColoringCategory.FLOWERS,
    thumbnailEmoji = "🐞",
    palette      = florconmariquitasPalette,
    regions      = regionsFromGrid(florconmariquitasGrid),
    renderMode   = ColoringRenderMode.PIXEL_GRID,
    gridWidth    = 40,
    gridHeight   = 42
)

//27 Zombi de Minecraft
private val zombiePalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(
            number = 1,
            color = Color(0xFF3A3A3A),
            label = "Negro y gris contornos"
        ),
        ColoringPaletteColor(
            number = 2,
            color = Color(0xFFFFFFFF),
            label = "Blanco gallina y nubes"
        ),
        ColoringPaletteColor(
            number = 3,
            color = Color(0xFFEF9D97),
            label = "Rosa cielo"
        ),
        ColoringPaletteColor(
            number = 4,
            color = Color(0xFF0AC82D),
            label = "Verde zombi y vegetación"
        ),
        ColoringPaletteColor(
            number = 5,
            color = Color(0xFF0FDCE1),
            label = "Celeste camiseta y espada"
        ),
        ColoringPaletteColor(
            number = 6,
            color = Color(0xFF0A37C3),
            label = "Azul pantalón y espada"
        ),
        ColoringPaletteColor(
            number = 7,
            color = Color(0xFFF5E619),
            label = "Amarillo pico y detalles"
        ),
        ColoringPaletteColor(
            number = 8,
            color = Color(0xFFA55F30),
            label = "Marrón tierra y madera"
        ),
        ColoringPaletteColor(
            number = 9,
            color = Color(0xFFE61914),
            label = "Rojo cresta"
        )
    )
)

private val zombieGrid = listOf(
    "3333333222233333333333322333333322333333",
    "3333333222233333333332222233333222223333",
    "3333322222223333333333333333333222223333",
    "3333322222223333333333333333322222222233",
    "3332222222222233333333333333222222222223",
    "3333333333333333111111111133333333333333",
    "3333333333333311444444444411333333333333",
    "3333322333333314444444444441333333333333",
    "3333222233333314444444444441333333333333",
    "3333333333333314444444444441333333322333",
    "3333333333333314444444444441333333222333",
    "3311133333333314444444444441333333333333",
    "3315213333333314444111441111333333333333",
    "3312521333333314444111441111333333333333",
    "3331252133333314444444444441333333333333",
    "3333125213333311444441111441333333333333",
    "3333312521311331144441441441333344444433",
    "3333331252161315111111111111333344494433",
    "3333333121613155515544451513333344444433",
    "3322333316181455515554551551333349449433",
    "3222233161888444415555551444113344444433",
    "3333333113111844155555511444413333883333",
    "3333333333144111555555511111111333883333",
    "4444444433144131555555512222222113883333",
    "8888888833111131666666512222222214444444",
    "8888888833333331666666612211222114444444",
    "4444444444444441166661612211222114474444",
    "4447444444444444166666112217777771444444",
    "4444444444111111116661112217777771444444",
    "4444444441122222216661212217777771444444",
    "4444444441222222216661212211111111444444",
    "4444447441222222214441222221999144444474",
    "4444444444122222214441222221999144444444",
    "4744444444411222211112222221999144444444",
    "4444444444412112212222222222111888844444",
    "4447444444412221112222222222218888888848",
    "4444444444412222222222222222218888888888",
    "7444444444411222222222222222218888888888",
    "4444444488881112222222222222218888888888",
    "4444488888888811112222222222214488888888",
    "4488888888888817712222222222214444488888",
    "8888888888841117111111111111114444444488",
    "8888888844417171144444171444444444444444",
    "8888844444441771444444417144114444444444",
    "8844444444444177114444441711771444444444",
    "4444444444444177711444444177714444444444",
    "4444444444444411114444444171144444744444",
    "4474444474444444444444444111444444444444"
)

private val zombiMinecraft= ColoringDrawing(
    id           = "chikenYoky",
    title        = "Zombi de Minecraft",
    category     = ColoringCategory.CHARACTERS,
    thumbnailEmoji = "🧟",
    palette      = zombiePalette,
    regions      = regionsFromGrid(zombieGrid),
    renderMode   = ColoringRenderMode.PIXEL_GRID,
    gridWidth    = 40,
    gridHeight   = 48
)

//28 Hombre de nieve

private val snowManPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(number = 1, color = Color(0xFF080808), label = "Negro contorno"),
        ColoringPaletteColor(number = 2, color = Color(0xFF484848), label = "Gris oscuro"),
        ColoringPaletteColor(number = 3, color = Color(0xFF0040A0), label = "Azul oscuro"),
        ColoringPaletteColor(number = 4, color = Color(0xFF10A0D0), label = "Celeste"),
        ColoringPaletteColor(number = 5, color = Color(0xFFB0E0E0), label = "Celeste claro"),
        ColoringPaletteColor(number = 6, color = Color(0xFFC02070), label = "Rosa"),
        ColoringPaletteColor(number = 7, color = Color(0xFFE00000), label = "Rojo"),
        ColoringPaletteColor(number = 8, color = Color(0xFFE87820), label = "Naranja"),
        ColoringPaletteColor(number = 9, color = Color(0xFFF0C020), label = "Amarillo")
    )
)

private val snowmanGrid = listOf(
    "4444444444444444444444444444444444444444",
    "4400444444444444111222222244444444444444",
    "4444444440044444111122222144444404444004",
    "4444444440044421111122222224444404444404",
    "4444444444444421111122222224444444444444",
    "4444444444444421111122222224444444444444",
    "4444444044344421111112222224444444444444",
    "4444444444444426666667777774444404444440",
    "4004444444444466666667777774444444444444",
    "4444444444443222222112111774341444444444",
    "4444444444411111112221111122114444044444",
    "4444444444411115555555555555114444044444",
    "4444444444444115555555555555434444444444",
    "4444444444443555550000000000044444444444",
    "4444440444445550000120000120044444444444",
    "4444444444445550000110000110044444444444",
    "4444444444445550000000000899099834444444",
    "4044444444445550000000778879799244044444",
    "4004444444445550001000777778763444044444",
    "4444444444443555000100777750044444444444",
    "4444444400444355000011110000434444444444",
    "5000444444446665555000000006644444404444",
    "0000004444446666666655555567744404444444",
    "0000000044446666666766665777644404444445",
    "5555000004446666667766677777644444444445",
    "5555500000433626667766677776644444445555",
    "5555555000035556667766666666500444555555",
    "5555555555355556667755555555000555555555",
    "5555555533550556667750001200000055555555",
    "5555555535550556666650001100000005555550",
    "0000555533550556666650000000000005500000",
    "0000555535550556666650000000000005500000",
    "0000000035550557767650001200000005000000",
    "5500000033555556656500001100000005505555",
    "5555555535555555555000000000000005555555",
    "5555555533555550050000000000000055525555",
    "5555555555355550000000000000000050000000",
    "0005055003355520000000001200000500000000",
    "0000000000335555000000001100055400000000",
    "0000544444433555555000000005540000005550",
    "5444444444444335555555555554444550000000",
    "0000444444444444444444444444000000000000"
)

private val SnowMan= ColoringDrawing(
    id           = "snowMan",
    title        = "Hombre de nieve",
    category     = ColoringCategory.NATURE,
    thumbnailEmoji = "☃️",
    palette      = snowManPalette,
    regions      = regionsFromGrid(snowmanGrid),
    renderMode   = ColoringRenderMode.PIXEL_GRID,
    gridWidth    = 40,
    gridHeight   = 42
)

// 29 Yoshy

private val yoshiPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(
            number = 1,
            color = Color(0xFF1F1D17),
            label = "Negro contornos"
        ),
        ColoringPaletteColor(
            number = 2,
            color = Color(0xFF1E7D50),
            label = "Verde oscuro sombras"
        ),
        ColoringPaletteColor(
            number = 3,
            color = Color(0xFF56A759),
            label = "Verde cuerpo"
        ),
        ColoringPaletteColor(
            number = 4,
            color = Color(0xFF7BC158),
            label = "Verde claro detalles"
        ),
        ColoringPaletteColor(
            number = 5,
            color = Color(0xFFB03F42),
            label = "Rojo zapatos y accesorios"
        ),
        ColoringPaletteColor(
            number = 6,
            color = Color(0xFFE87749),
            label = "Naranja detalles"
        )
    )
)


private val yoshiGrid = listOf(
    "000000000000001101100000000",
    "000000000000014414410000000",
    "000000000000124000001000000",
    "000000000111120010101000000",
    "000000001566100010101000000",
    "000000001551100000001110000",
    "000000001114310001014441000",
    "000000015134341114144444100",
    "000000155134300043444141410",
    "000000155123000033444444410",
    "000000011123000013344444410",
    "000000001122000012333444410",
    "000000001512200112233333310",
    "000000000111220012222333100",
    "000000000151230001222211000",
    "000000111112330011111100000",
    "000001601112300011100000000",
    "000115611344300010410000000",
    "011101142341000011041000000",
    "014311443410000011141000000",
    "010213440041000011441000000",
    "010023440011000114441000000",
    "001022343441000113331000000",
    "001001233310001111110000000",
    "000111111100001000000000000",
    "000155661001111000000000000",
    "000155661116111000000000000",
    "001555506155660100000000000",
    "001555666155556100000000000",
    "001111111111111100000000000"
)

private val yoshi= ColoringDrawing(
    id           = "yoshi",
    title        = "Yoshi",
    category     = ColoringCategory.CHARACTERS,
    thumbnailEmoji = "🐲",
    palette      = yoshiPalette,
    regions      = regionsFromGrid(yoshiGrid),
    renderMode   = ColoringRenderMode.PIXEL_GRID,
    gridWidth    = 27,
    gridHeight   = 30
)

//30 WALL-E

private val wallEPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(
            number = 1,
            color = Color(0xFF242424),
            label = "Negro contornos"
        ),
        ColoringPaletteColor(
            number = 2,
            color = Color(0xFF646464),
            label = "Gris oscuro"
        ),
        ColoringPaletteColor(
            number = 3,
            color = Color(0xFFC8C8C8),
            label = "Gris claro metálico"
        ),
        ColoringPaletteColor(
            number = 4,
            color = Color(0xFF663817),
            label = "Marrón oxidado"
        ),
        ColoringPaletteColor(
            number = 5,
            color = Color(0xFFB99B72),
            label = "Beige y detalles"
        ),
        ColoringPaletteColor(
            number = 6,
            color = Color(0xFFF2D94E),
            label = "Amarillo cuerpo"
        ),
        ColoringPaletteColor(
            number = 7,
            color = Color(0xFFE52B27),
            label = "Rojo indicador"
        )
    )
)

private val wallEGrid = listOf(
    "00000000000000004444044440000000000",
    "00000000000444445554445554400000000",
    "00000000444445111554545511154400000",
    "00000044554551155154545115515540000",
    "00004445545551112154545111215554000",
    "00045545545551112154545111215554000",
    "00045545545551121154545112115554000",
    "00045575545555111545554511155554000",
    "00045545554555555445555455555540000",
    "00004474555455544664555544555400000",
    "00000000447444446666444444444000000",
    "00000000040004026666400000000000000",
    "00000000004440002666620000000000000",
    "00000000000000004666620000000000000",
    "00000000000000024444420000000000000",
    "00000000000000466666200000000000000",
    "00000044222224224444442222220000000",
    "00000266666613331333333313340000000",
    "00002444333315531555111113542000000",
    "00046635222315531666166113525220000",
    "00026355555215531666116113525552000",
    "00044455222222231555111113522222222",
    "00001611255255255555555555522552552",
    "00011111255255266666666666622552552",
    "00111444425525526666666666644255255",
    "00144144425525526666666666624255255",
    "00144144425525526666666666624255255",
    "01111114442222266666666666624412222",
    "01114411444126666616161677644441000",
    "01114411444146666616161677624441000",
    "14411111747446666666666666624444100",
    "14441144144442422442422422221444100",
    "14441144147441000000144411441444410",
    "14441144144441000000144411441444410",
    "14411111444441000000144111117474710"
)

private val WallE= ColoringDrawing(
    id           = "WallE",
    title        = "WALL-E",
    category     = ColoringCategory.CHARACTERS,
    thumbnailEmoji = "🤖",
    palette      = wallEPalette,
    regions      = regionsFromGrid(wallEGrid),
    renderMode   = ColoringRenderMode.PIXEL_GRID,
    gridWidth    = 35,
    gridHeight   = 35
)

//31Ramo de Tulipanes

private val tulipanesPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(number = 1, color = Color(0xFFA30657), label = "Rosa oscuro contorno"),
        ColoringPaletteColor(number = 2, color = Color(0xFFC50364), label = "Magenta oscuro"),
        ColoringPaletteColor(number = 3, color = Color(0xFFF83C8D), label = "Rosa intenso"),
        ColoringPaletteColor(number = 4, color = Color(0xFFFA5C9C), label = "Rosa medio"),
        ColoringPaletteColor(number = 5, color = Color(0xFFFB87BB), label = "Rosa claro"),
        ColoringPaletteColor(number = 6, color = Color(0xFFFDA9D0), label = "Rosa pastel"),
        ColoringPaletteColor(number = 7, color = Color(0xFF0E5F18), label = "Verde oscuro"),
        ColoringPaletteColor(number = 8, color = Color(0xFF57A907), label = "Verde hojas"),
        ColoringPaletteColor(number = 9, color = Color(0xFF85CE14), label = "Verde claro")
    )
)

private val tulipanesGrid = listOf(
    "00000000000200000000000",
    "00000000002620000000000",
    "00000000206660200000000",
    "00000000262626200000000",
    "00000002366266420000000",
    "00025202366266320252000",
    "00225522356266322552200",
    "02662620236263202626620",
    "26666242024242024266632",
    "23466642001110024666432",
    "02456642000700024665420",
    "02446542000700724564420",
    "00244420700707702444200",
    "00022700770708700722000",
    "77700770790779707600777",
    "07877070797789707077870",
    "00799777088797077799700",
    "00789997079787079998700",
    "00078888778787788887000",
    "00007777707770777770000",
    "00000222217771222200000",
    "00002566532523666520000",
    "00002562222422226520000",
    "00000266621112666200000",
    "00000222243845222200000",
    "00000002557075620000000",
    "00000026627072662000000",
    "00000266207070266200000",
    "00000224007070042200000",
    "00000002007070020000000"
)

private val RamoTulipanes= ColoringDrawing(
    id           = "RamoTulipanes",
    title        = "Ramo de Tulipanes",
    category     = ColoringCategory.FLOWERS,
    thumbnailEmoji = "🌷",
    palette      = tulipanesPalette,
    regions      = regionsFromGrid(tulipanesGrid),
    renderMode   = ColoringRenderMode.PIXEL_GRID,
    gridWidth    = 23,
    gridHeight   = 30
)

//33 Ramo de girasoles
private val ramoGirasolesPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(
            number = 1,
            color = Color(0xFF1A1A1A),
            label = "Negro contorno"
        ),
        ColoringPaletteColor(
            number = 2,
            color = Color(0xFFFEF070),
            label = "Amarillo dorado"
        ),
        ColoringPaletteColor(
            number = 3,
            color = Color(0xFFFFEE96),
            label = "Amarillo claro"
        ),
        ColoringPaletteColor(
            number = 4,
            color = Color(0xFF9E6440),
            label = "Marrón centros"
        ),
        ColoringPaletteColor(
            number = 5,
            color = Color(0xFFC4F89A),
            label = "Verde claro"
        ),
        ColoringPaletteColor(
            number = 6,
            color = Color(0xFF86DB6F),
            label = "Verde oscuro"
        )
    )
)

private val ramoGirasolesGrid = listOf(
    "00000000000110100000000000",
    "00000000011221211000000000",
    "00000000122222222101110000",
    "00000001222144122216510000",
    "00011101221444412216610000",
    "00015613121444412221100000",
    "00016113121444412112211000",
    "00011222212144121222222100",
    "00122211221211212211122210",
    "01222144122122122144412221",
    "01221444412211221444441221",
    "12221444412221121444441210",
    "01221444412221222144412221",
    "01222144122216122211122210",
    "00122211222166612222222100",
    "00011332221111111112211000",
    "00001111113333333331110000",
    "00000133333333333333100000",
    "00000133333333333333100000",
    "00000013333333333331000000",
    "00000001333333333310000000",
    "00000000111133111100000000",
    "00000001555511555510000000",
    "00000001551155115510000000",
    "00000001555555555510000000",
    "00000000115511551100000000",
    "00000000155133155100000000",
    "00000000015133151000000000",
    "00000000001333310000000000",
    "00000000000111100000000000",
    "00000000000000000000000000"
)

private val Ramogirasoles= ColoringDrawing(
    id           = "RamoGirasoles",
    title        = "Ramo de giralos",
    category     = ColoringCategory.FLOWERS,
    thumbnailEmoji = "🌻",
    palette      = ramoGirasolesPalette,
    regions      = regionsFromGrid(ramoGirasolesGrid),
    renderMode   = ColoringRenderMode.PIXEL_GRID,
    gridWidth    = 26,
    gridHeight   = 31
)

//34 Personake yuyutsu

private val personajeYPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(number = 1, color = Color(0xFF000000), label = "Negro contorno"),
        ColoringPaletteColor(number = 2, color = Color(0xFFD6CBE8), label = "Lila claro"),
        ColoringPaletteColor(number = 3, color = Color(0xFF512A91), label = "Morado vestimenta"),
        ColoringPaletteColor(number = 4, color = Color(0xFF68686F), label = "Gris detalles"),
        ColoringPaletteColor(number = 5, color = Color(0xFFF0C9AA), label = "Color piel"),
        ColoringPaletteColor(number = 6, color = Color(0xFFE9A6A8), label = "Rosa detalles")
    )
)

private val personajeYGrid = listOf(
    "00000000001000000000",
    "00000110010100100000",
    "00001241010101010000",
    "00001200100010010000",
    "20101220002000221000",
    "24101400002222210222",
    "01010200000000001000",
    "01000000000000001100",
    "00100220005000000001",
    "01000220000000000100",
    "10000220000000005001",
    "01353555555555535310",
    "13353005305355353331",
    "01335335335335353310",
    "01441111111111114410",
    "01441111111111114410",
    "01544111444441144510",
    "01541111111111114510",
    "00111111155511111100",
    "00012555555555551000",
    "00001333313333310000",
    "00000111311131100000",
    "00001333313333310000",
    "00001333313333310000",
    "00013133313333131000",
    "00013133313333131000",
    "00013133313333131000",
    "00012133313333121000",
    "22041111111111114222",
    "20001111111111110020",
    "20022113331333100020",
    "00000041310131000000",
    "00000041310131000000",
    "00000241310131000000",
    "00000220100010000000"
)


private val PersonajeDeYuyutsu= ColoringDrawing(
    id           = "Yuyutsu",
    title        = "Saturo Gojo",
    category     = ColoringCategory.CHARACTERS,
    thumbnailEmoji = "🌲",
    palette      = personajeYPalette,
    regions      = regionsFromGrid(personajeYGrid),
    renderMode   = ColoringRenderMode.PIXEL_GRID,
    gridWidth    = 20,
    gridHeight   = 35
)

//35 Arbol de navidad
private val arbolNavidadPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(number = 1, color = Color(0xFF313930), label = "Negro contorno"),
        ColoringPaletteColor(number = 2, color = Color(0xFF127619), label = "Verde oscuro sombras"),
        ColoringPaletteColor(number = 3, color = Color(0xFF4CDB55), label = "Verde árbol"),
        ColoringPaletteColor(number = 4, color = Color(0xFFE2B65A), label = "Amarillo y naranja"),
        ColoringPaletteColor(number = 5, color = Color(0xFFD3166F), label = "Rojo y rosa adornos"),
        ColoringPaletteColor(number = 6, color = Color(0xFF1DA1CD), label = "Azul adornos"),
        ColoringPaletteColor(number = 7, color = Color(0xFF604C2F), label = "Marrón tronco"),
        ColoringPaletteColor(number = 8, color = Color(0xFFE6F4EC), label = "Blanco detalles"),
        ColoringPaletteColor(number = 9, color = Color(0xFF9BE3E6), label = "Azul celeste fondo")
    )
)


private val arbolNavidadGrid = listOf(
    "99999999999911999999999999",
    "99999999999911999999999999",
    "99999999999144199999999999",
    "99999999911144111999999999",
    "99999999144411444199999999",
    "99999999914411441999999999",
    "99999999991444419999999999",
    "99999999991444419999999999",
    "99999999914711741999999999",
    "99999999917133171999999999",
    "99999999111333311199999999",
    "99999999133333333199999999",
    "99999911333373333311999999",
    "99999112333573333321199999",
    "99999122233733333222199999",
    "99999913233333343231999999",
    "99999913333333333331999999",
    "99999133853333333333199999",
    "99991233553333333863219999",
    "99912333333333333663321999",
    "99912223333334333332221999",
    "99991333333334333333319999",
    "99991333113333331133319999",
    "99913331811333318113331999",
    "99123331111333311113332199",
    "91233333113333331133333219",
    "91222333333333333338522219",
    "99113863331333313335531199",
    "99123663333111133333332199",
    "91223333333333333333332219",
    "12223333333333338533332221",
    "12222333384333335533322221",
    "12222222244222222222222221",
    "91222222222222222222222219",
    "99111111112222221111111199",
    "99999999911111111999999999",
    "99999999917777771999999999",
    "99999999911111111999999999"
)

private val ArbolDeNavidad= ColoringDrawing(
    id           = "arbolnavidad",
    title        = "Arbol de Navidad :)",
    category     = ColoringCategory.NATURE,
    thumbnailEmoji = "💜",
    palette      = arbolNavidadPalette,
    regions      = regionsFromGrid(arbolNavidadGrid),
    renderMode   = ColoringRenderMode.PIXEL_GRID,
    gridWidth    = 26,
    gridHeight   = 38
)

//36 PUKA
private val pukaPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(
            number = 1,
            color = Color(0xFF222222),
            label = "Negro contorno"
        ),
        ColoringPaletteColor(
            number = 2,
            color = Color(0xFFC81020),
            label = "Rojo corazones y detalles"
        ),
        ColoringPaletteColor(
            number = 3,
            color = Color(0xFFF3EAE8),
            label = "Rosa piel"
        )
    )
)

private val pukaGrid = listOf(
    "000000000000000000000000000000000000000",
    "000000000000000002202200000000000000000",
    "000000000000000022222220000000000000000",
    "001100000000000022222220000000000000000",
    "111110000000000002222200000000000000000",
    "111110001111110000222000000000000000000",
    "111111111111111100020000111111111000000",
    "111112111111111110000011111111111111110",
    "111122221111111111000131111111111111110",
    "011111221111111333101333111111111111111",
    "001111111111113333311333311111111111111",
    "001111111111111113313333331111112111110",
    "001111111111100011313333331111122211110",
    "001111111111100001313333333111112111100",
    "001111111111100101313331113111111111100",
    "001111111111110001313313333311111111100",
    "000111111111311113313333333311111111000",
    "000011111111333333313333333311111111000",
    "000001111111333333111133333331111100000",
    "000000111111111111100111111111111100000",
    "000000001111111100000000122211222211000",
    "000000001111111100000000122211222211000",
    "000000001111111100000000122221111110000",
    "000000001111111100000000122222222210000",
    "000000000112211000000000122222222111000",
    "000000000012210000000000122222111111000",
    "000000000012210000000000122211000000000",
    "000000000011110000000000111110000000000",
    "000000000001110000000000001110000000000",
    "000000000001110000000000001110000000000"
)

private val Puka= ColoringDrawing(
    id           = "puka",
    title        = "Puka",
    category     = ColoringCategory.CHARACTERS,
    thumbnailEmoji = "❤️",
    palette      = pukaPalette,
    regions      = regionsFromGrid(pukaGrid),
    renderMode   = ColoringRenderMode.PIXEL_GRID,
    gridWidth    = 39,
    gridHeight   = 30
)

//37

private val satoroPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(number = 1, color = Color(0xFF171717), label = "Negro contorno"),
        ColoringPaletteColor(number = 2, color = Color(0xFF3157C8), label = "Azul principal"),
        ColoringPaletteColor(number = 3, color = Color(0xFFE9B9A9), label = "Piel"),
        ColoringPaletteColor(number = 4, color = Color(0xFF824331), label = "Marrón"),
        ColoringPaletteColor(number = 5, color = Color(0xFFE52C35), label = "Rojo intenso"),
        ColoringPaletteColor(number = 6, color = Color(0xFF243D91), label = "Azul oscuro"),
        ColoringPaletteColor(number = 7, color = Color(0xFFFFE6C7), label = "Crema claro"),
        ColoringPaletteColor(number = 8, color = Color(0xFFEFA9B4), label = "Rosa"),
        ColoringPaletteColor(number = 9, color = Color(0xFF77732A), label = "Verde oliva"),
        ColoringPaletteColor(number = 10, color = Color(0xFFC49B42), label = "Dorado"),
        ColoringPaletteColor(number = 11, color = Color(0xFFD68B91), label = "Rosa oscuro"),
        ColoringPaletteColor(number = 12, color = Color(0xFFB66B70), label = "Rosa rojizo"),
        ColoringPaletteColor(number = 13, color = Color(0xFFB9DCD3), label = "Verde muy claro")
    )
)

private val satoroGrid = listOf(
    "0000000100010000000",
    "0000001311112100000",
    "0000011123332111000",
    "0001113333333331110",
    "0011333333333333331",
    "0001233333333333210",
    "0013333333333333331",
    "1133333333333333331",
    "0133333333333333310",
    "1132337777777773311",
    "0112777777777772110",
    "0111777777777771110",
    "0131719977779971710",
    "0131713977773971710",
    "0013710077777003710",
    "0001188777777881000",
    "0000144554455441000",
    "0000144445444444100",
    "0000115544554411000",
    "0000162222221012100",
    "0001161226666616100",
    "0001161222222266100",
    "0001164226666664100",
    "0001167222222267100",
    "0000111111111111000",
    "0000016661666110000",
    "0000016620066210000",
    "0000001620162100000",
    "0000001450145100000",
    "0000001110111000000"
)

private val Satoro= ColoringDrawing(
    id           = "satoro",
    title        = "Satoro",
    category     = ColoringCategory.CHARACTERS,
    thumbnailEmoji = "👹",
    palette      = satoroPalette,
    regions      = regionsFromGrid(satoroGrid),
    renderMode   = ColoringRenderMode.PIXEL_GRID,
    gridWidth    = 19,
    gridHeight   = 30
)

//38 Recuadro figuras

private val miniFigurasPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(number = 1, color = Color(0xFF171717), label = "Negro contorno"),
        ColoringPaletteColor(number = 2, color = Color(0xFF8A4B24), label = "Marrón"),
        ColoringPaletteColor(number = 3, color = Color(0xFFD99A5B), label = "Marrón claro"),
        ColoringPaletteColor(number = 4, color = Color(0xFFEC78A8), label = "Rosa"),
        ColoringPaletteColor(number = 5, color = Color(0xFFE53935), label = "Rojo"),
        ColoringPaletteColor(number = 6, color = Color(0xFFFFC928), label = "Amarillo"),
        ColoringPaletteColor(number = 7, color = Color(0xFF36A852), label = "Verde"),
        ColoringPaletteColor(number = 8, color = Color(0xFF32A9E0), label = "Azul"),
        ColoringPaletteColor(number = 9, color = Color(0xFF7652B8), label = "Morado")
    )
)

private val miniFigurasGrid = listOf(
    "000111111000001111001100001111111100",
    "001122221100012221122210012222222210",
    "011222222110122222222221123333333321",
    "112222222211122222222221123000000321",
    "122233322221122222222221120000000021",
    "122233322221012221122210120000000021",
    "122233322221001221122100120000000021",
    "122222222221000122221000120000000021",
    "112222222211001122221100120000000021",
    "011222222110011220022110120000000021",
    "001111111100001100001100012000000210",
    "000000000000000000000000001111111100",
    "000006000000000088000000001111110000",
    "000666600000000888800000011400411100",
    "006666660000008888880000114400044111",
    "066666666000088888888000144000004441",
    "006666660000088888888000144000004441",
    "000666600000008888880000114000004411",
    "000777000000000888800000014404044410",
    "007777700000000088000000001444444100",
    "007070700000000008000000000144441000",
    "007777700000000000000000000014410000",
    "000770000000000000000000000000000000",
    "000000000000000000000000000000000000"
)

private val MiniFiguras= ColoringDrawing(
    id           = "Mini_figuras",
    title        = "Mini figuras ",
    category     = ColoringCategory.OBJECTS,
    thumbnailEmoji = "👀",
    palette      = miniFigurasPalette,
    regions      = regionsFromGrid(miniFigurasGrid),
    renderMode   = ColoringRenderMode.PIXEL_GRID,
    gridWidth    = 36,
    gridHeight   = 24
)

//39 Deadpool

private val deadpoolPalette = ColoringPalette(
    colors = listOf(
        ColoringPaletteColor(
            number = 1,
            color = Color(0xFF3C3635),
            label = "Negro contorno"
        ),
        ColoringPaletteColor(
            number = 2,
            color = Color(0xFFFB2222),
            label = "Rojo traje"
        ),
        ColoringPaletteColor(
            number = 3,
            color = Color(0xFF6F6C6D),
            label = "Gris oscuro"
        ),
        ColoringPaletteColor(
            number = 4,
            color = Color(0xFF9E9998),
            label = "Gris claro"
        ),
        ColoringPaletteColor(
            number = 5,
            color = Color(0xFF6B221F),
            label = "Marrón empuñadura"
        )
    )
)

private val deadpoolGrid = listOf(
    "00000000005555550000000",
    "00000000552222225500000",
    "00000005222222222250000",
    "00000012222222222221000",
    "00000012222222222225000",
    "00000122222222222222100",
    "00000122222222222222100",
    "00000122222222222222100",
    "00000122222344222224100",
    "00000122223334442244100",
    "11000012223300442244100",
    "13100012223300042241000",
    "01310001222333442241000",
    "00131000122233422221000",
    "00013101312222222210000",
    "00001113331122222100000",
    "00000133333311111210000",
    "00000133331322222231000",
    "00001313331322222231000",
    "00001233313112222211000",
    "00013223133332222231100",
    "00013322113332222231100",
    "00012331001332222231100",
    "00122210001132211131310",
    "00122210001313102011210",
    "00133310013333102011210",
    "00122221013322211131310",
    "00122221133222222231221",
    "00122212132222121231121",
    "00012211122222112221121",
    "00001111222222122221111",
    "00000012222221122221000",
    "00000012121221122121000",
    "00000012112210122111000",
    "00000122222100122221000",
    "00000133333100133331000",
    "00000133331000133331000",
    "00001333331000133332100",
    "00001222310000013322210",
    "00001222210000001111110",
    "00001111110000000000000"
)

private val Deadpool= ColoringDrawing(
    id           = "deadpool",
    title        = "Deadpool",
    category     = ColoringCategory.CHARACTERS,
    thumbnailEmoji = "🔴",
    palette      = deadpoolPalette,
    regions      = regionsFromGrid(deadpoolGrid),
    renderMode   = ColoringRenderMode.PIXEL_GRID,
    gridWidth    = 23,
    gridHeight   = 41
)

// ── Catálogo completo ───────────────────────────────────────────────────────
val coloringCatalog: List<ColoringDrawing> = listOf(

    florSimple,
    ramenBowl,
    ArbolDeNavidad,
    princesaysapo,
    Satoro,
    RamoTulipanes,
    Ramogirasoles,
    cuteFox,
    FlorYMariquitas,
    magicFrog,
    yoshi,
    PersonajeDeYuyutsu,
    PrincesaJazmin,
    christmasTree,
    catberri,
    creeperFace,
    zombiMinecraft,
    Deadpool,
    cuteCat,
    SailorMoon,
    WallE,
    tntBlock,
    steck,
    MiniFiguras,
    spiderman,
    Puka,
    batman,
    lasirenita,
    princesaysapo2,
    sunflower,
    start,
    lunaKirby,
    MarioBross,
    perri,
    plipup,
    rose,
    SnowMan,
    batman2,
    snoopy
    // Próximos dibujos se agregan aquí, uno por línea.
).map { it.autoFitGrid() }

/** Índice por categoría — evita recorrer todo el catálogo por cada tab de la UI. */
val coloringCatalogByCategory: Map<ColoringCategory, List<ColoringDrawing>> by lazy {
    coloringCatalog.groupBy { it.category }
}

/** Índice por id — usado por el ViewModel al cargar un dibujo específico y por [ColoringDrawing.requiredPreviousId]. */
val coloringCatalogById: Map<String, ColoringDrawing> by lazy {
    coloringCatalog.associateBy { it.id }
}
