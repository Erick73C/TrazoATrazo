package com.example.trazoatrazo.domain.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Un color dentro de la paleta de un dibujo para colorear.
 *
 * Cada dibujo tiene su propia paleta (a diferencia del Editor de Píxeles,
 * que usa una paleta global) — así cada ilustración puede tener el número
 * de colores exacto que necesita, sin desperdiciar espacio en la UI con
 * colores que ese dibujo no usa.
 *
 * [number] es el identificador que conecta este color con las regiones del
 * dibujo ([ColoringRegion.correctColorNumber]) — es lo que el usuario ve
 * dibujado dentro de cada zona y en el botón de la paleta.
 *
 * [label] es opcional y solo se usa como ayuda accesible/descriptiva
 * (ej. "Rojo pétalos"), no se muestra en el Canvas por defecto.
 */
@Immutable
data class ColoringPaletteColor(
    val number: Int,
    val color:  Color,
    val label:  String = ""
)

/**
 * Paleta completa de un [ColoringDrawing] — lista ordenada de colores
 * disponibles para ese dibujo específico.
 *
 * Se mantiene como wrapper (en vez de usar `List<ColoringPaletteColor>`
 * directo) para poder agregar validaciones/helpers propios de la paleta
 * sin tocar el modelo de dibujo.
 */
@Immutable
data class ColoringPalette(
    val colors: List<ColoringPaletteColor>
) {
    /** Busca el color asociado a un número de paleta. Null si no existe. */
    fun colorFor(number: Int): Color? =
        colors.firstOrNull { it.number == number }?.color

    /** Total de colores distintos en la paleta (útil para UI/progreso). */
    val size: Int get() = colors.size
}