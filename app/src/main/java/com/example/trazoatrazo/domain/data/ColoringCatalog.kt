package com.example.trazoatrazo.domain.data

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.trazoatrazo.data.local.repository.ColoringRepository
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
    gridWidth    = 20,
    gridHeight   = 27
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




// ── Catálogo completo ───────────────────────────────────────────────────────
val coloringCatalog: List<ColoringDrawing> = listOf(
    florSimple,
    ramenBowl,
    cuteFox,
    christmasTree,
    creeperFace,
    cuteCat,
    tntBlock,
    steck,
    spiderman,
    batman,
    sunflower,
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
