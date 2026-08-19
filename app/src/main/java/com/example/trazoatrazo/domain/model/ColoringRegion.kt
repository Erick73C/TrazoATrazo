package com.example.trazoatrazo.domain.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset

/**
 * Una región (zona) individual dentro de un [ColoringDrawing].
 *
 * Soporta DOS formas de definir su forma/posición, según
 * [ColoringDrawing.renderMode]:
 *
 *  - **VECTOR**: [outline] define un polígono cerrado con coordenadas
 *    normalizadas (0f..1f) — usado para dibujos con formas orgánicas
 *    libres, como "Flor Simple".
 *  - **PIXEL_GRID**: [cellRow]/[cellCol] ubican esta región como UNA celda
 *    dentro de la cuadrícula de [ColoringDrawing.gridWidth] × [ColoringDrawing.gridHeight]
 *    — usado para dibujos estilo pixel art (como el ejemplo del bowl de
 *    ramen). Aquí NO se usa [outline]; el Canvas calcula el rectángulo de
 *    la celda directamente a partir de fila/columna + tamaño de grid.
 *
 * Solo uno de los dos grupos de campos aplica según el modo — se dejan
 * ambos nullable/con default en el mismo modelo (en vez de una sealed
 * class con dos subtipos) porque el resto del sistema (progreso, Room,
 * paleta, detección de acierto) es 100% agnóstico a la forma real de la
 * región: todo opera sobre `region.id` y `region.correctColorNumber` sin
 * importar si es un polígono o una celda. Una sealed class forzaría un
 * `when` en cada punto que ya no lo necesita.
 *
 * [id]                  Identificador único de la región dentro del dibujo.
 * [correctColorNumber]  Número de la paleta que corresponde pintar aquí.
 * [outline]             Polígono (modo VECTOR). Vacío en modo PIXEL_GRID.
 * [labelPosition]       Punto normalizado donde se dibuja el número guía
 *                        en modo VECTOR. En modo PIXEL_GRID se ignora — el
 *                        número siempre se centra en la celda.
 * [cellRow] / [cellCol] Posición en la cuadrícula (modo PIXEL_GRID),
 *                        0-indexado desde la esquina superior izquierda.
 */
@Immutable
data class ColoringRegion(
    val id:                 Int,
    val correctColorNumber: Int,
    val outline:            List<Offset> = emptyList(),
    val labelPosition:      Offset = outline.centroidOrZero(),
    val cellRow:            Int = -1,
    val cellCol:            Int = -1
)

/**
 * Centroide simple (promedio de vértices) usado como valor por defecto de
 * [ColoringRegion.labelPosition] en modo VECTOR. Válido para polígonos
 * simples; para formas muy irregulares es mejor pasar [ColoringRegion.labelPosition]
 * explícito al definir el dibujo.
 */
private fun List<Offset>.centroidOrZero(): Offset {
    if (isEmpty()) return Offset.Zero
    var sumX = 0f
    var sumY = 0f
    forEach { sumX += it.x; sumY += it.y }
    return Offset(sumX / size, sumY / size)
}