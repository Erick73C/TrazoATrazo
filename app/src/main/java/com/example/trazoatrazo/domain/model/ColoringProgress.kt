package com.example.trazoatrazo.domain.model

import androidx.compose.runtime.Immutable

/**
 * Progreso del usuario sobre un [ColoringDrawing] específico.
 *
 * A diferencia del dibujo (estático, vive en código), esto SÍ se persiste
 * en Room (`ColoringDrawingEntity` — capa siguiente) porque es dinámico y
 * propio de cada usuario/dispositivo. Un [ColoringDrawing.id] tiene como
 * máximo un [ColoringProgress] asociado (relación 1 a 1, se actualiza in
 * place mientras el usuario colorea, no se versiona por intento).
 *
 * [drawingId]          Id del [ColoringDrawing] al que pertenece este progreso.
 * [coloredRegionIds]    Ids de las regiones ([ColoringRegion.id]) ya
 *                        coloreadas correctamente. Un `Set` porque el orden
 *                        no importa y evita duplicados al reintentar.
 * [correctAttempts]     Contador de toques que acertaron el color a la
 *                        primera (o en reintentos) — usado para precisión.
 * [incorrectAttempts]   Contador de toques que fallaron el color de la
 *                        región tocada. Base del sistema de errores/estrellas.
 * [startedAt]           Timestamp de cuándo se abrió el dibujo por primera
 *                        vez (null = nunca se empezó). Sirve para calcular
 *                        [elapsedMillis] en vivo sin persistir un cronómetro.
 * [completedAt]         Timestamp de finalización. Null mientras no se
 *                        haya coloreado el 100% de las regiones.
 * [starsEarned]         Puntuación final (0..3), calculada una sola vez al
 *                        completar — ver [starsFor]. 0 = aún no completado.
 * [updatedAt]           Última vez que se modificó este progreso — usado
 *                        para ordenar/depurar, igual patrón que
 *                        `PixelDrawingEntity.updatedAt`.
 */
@Immutable
data class ColoringProgress(
    val drawingId:         String,
    val coloredRegionIds:  Set<Int> = emptySet(),
    val correctAttempts:   Int = 0,
    val incorrectAttempts: Int = 0,
    val startedAt:         Long? = null,
    val completedAt:       Long? = null,
    val starsEarned:       Int = 0,
    val updatedAt:         Long = System.currentTimeMillis(),
    val playTimeMillis: Long = 0L,
    val bestStars:      Int  = 0     // mejor puntuación histórica (sobrevive al "Repetir")
) {
    /** true si ya se coloreó completamente (usado antes de tener [totalRegions] a mano). */
    val isCompleted: Boolean get() = completedAt != null

    /** Cantidad de regiones ya coloreadas. */
    val coloredCount: Int get() = coloredRegionIds.size

    /**
     * Progreso 0f..1f respecto al total de regiones del dibujo.
     * Recibe [totalRegions] en vez de guardarlo aquí porque ese dato ya
     * vive en [ColoringDrawing] — evita duplicar la fuente de verdad.
     */
    fun progressFraction(totalRegions: Int): Float =
        if (totalRegions <= 0) 0f else (coloredCount.toFloat() / totalRegions).coerceIn(0f, 1f)

    /** Porcentaje entero listo para mostrar en UI (ej. "45%"). */
    fun progressPercent(totalRegions: Int): Int =
        (progressFraction(totalRegions) * 100).toInt()

    /**
     * Precisión 0f..1f = aciertos / (aciertos + errores).
     * 1f (100%) si aún no hubo ningún intento — evita mostrar "0% precisión"
     * en un dibujo recién abierto, que sería engañoso.
     */
    val accuracy: Float
        get() {
            val total = correctAttempts + incorrectAttempts
            return if (total == 0) 1f else correctAttempts.toFloat() / total
        }

    /** Precisión en porcentaje entero, lista para UI (ej. "92%"). */
    val accuracyPercent: Int get() = (accuracy * 100).toInt()

    /** Tiempo transcurrido en milisegundos. Usa `now` mientras no esté completado. */
    /** Tiempo jugado acumulado (ya no depende de startedAt/completedAt). */
    fun elapsedMillis(now: Long = System.currentTimeMillis()): Long = playTimeMillis

    /** true si alguna vez se completó, aunque luego se haya reiniciado. */
    val hasCompletedBefore: Boolean get() = bestStars > 0 || isCompleted
}

/**
 * Calcula las estrellas ganadas (1..3) a partir de la precisión final.
 * Se llama una sola vez, al detectar que [ColoringProgress.coloredCount]
 * alcanzó [ColoringDrawing.totalRegions] — ver flujo en el ViewModel.
 *
 * Umbrales:
 *  - 3 ⭐ : sin errores (accuracy == 100%)
 *  - 2 ⭐ : pocos errores (accuracy >= 80%)
 *  - 1 ⭐ : muchos errores (accuracy < 80%)
 */
fun starsFor(accuracy: Float): Int = when {
    accuracy >= 1f    -> 3
    accuracy >= 0.8f  -> 2
    else              -> 1
}

/** Nombre visible: "???" hasta que el dibujo se haya completado al menos una vez. */
fun ColoringDrawing.displayTitle(progress: ColoringProgress): String =
    if (progress.hasCompletedBefore) title else "???"