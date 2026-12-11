package com.example.trazoatrazo.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Fila de Room que persiste el progreso del usuario sobre un dibujo de
 * colorear — es la contraparte persistida de [com.example.trazoatrazo.domain.model.ColoringProgress].
 *
 * A diferencia del Editor de Píxeles ([PixelDrawingEntity] + [StrokeEntity]),
 * aquí NO se versiona cada trazo individual: el dibujo en sí es estático y
 * vive en el catálogo de código (`ColoringCatalog.kt`), así que solo hace
 * falta persistir el **estado acumulado** del progreso, no un historial de
 * pasos para reproducir animación.
 *
 * [drawingId] es la clave primaria y coincide 1 a 1 con
 * [com.example.trazoatrazo.domain.model.ColoringDrawing.id] — NO es
 * autogenerado porque el id ya lo define el catálogo estático.
 *
 * [coloredRegionIdsRaw] guarda el `Set<Int>` de regiones coloreadas como
 * CSV simple ("0,3,4,7") en vez de una tabla relacionada — para este caso
 * de uso (progreso de un solo dibujo, sin necesidad de queries por región
 * individual) es más simple que crear una entidad+DAO extra, mismo criterio
 * pragmático que ya usa [com.example.trazoatrazo.data.PixelArtworkPreferences]
 * al codificar píxeles como texto plano.
 */
@Entity(tableName = "coloring_progress")
data class ColoringDrawingEntity(
    @PrimaryKey
    val drawingId:           String,
    val coloredRegionIdsRaw: String = "",   // CSV de Ints, ej: "0,3,4,7"
    val correctAttempts:     Int = 0,
    val incorrectAttempts:   Int = 0,
    val startedAt:           Long? = null,
    val completedAt:         Long? = null,
    val starsEarned:         Int = 0,
    val updatedAt:           Long = System.currentTimeMillis(),
    val playTimeMillis: Long = 0L,
    val bestStars:      Int  = 0
)