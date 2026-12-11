package com.example.trazoatrazo.data.local.repository

import com.example.trazoatrazo.data.local.dao.ColoringDrawingDao
import com.example.trazoatrazo.data.local.entity.ColoringDrawingEntity
import com.example.trazoatrazo.domain.model.ColoringProgress
import com.example.trazoatrazo.domain.model.starsFor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Capa entre el [ColoringDrawingDao] y el ViewModel — mismo rol que
 * [PixelArtRepository], pero mucho más ligero porque no hay relación de
 * trazos que resolver, solo mapeo Entity ↔ Domain.
 */
class ColoringRepository(private val dao: ColoringDrawingDao) {

    // ── Lectura ──────────────────────────────────────────────────────────────

    fun observeProgress(drawingId: String): Flow<ColoringProgress> =
        dao.observeProgress(drawingId).map { entity ->
            entity?.toDomain() ?: ColoringProgress(drawingId = drawingId)
        }

    suspend fun getProgress(drawingId: String): ColoringProgress =
        dao.getProgress(drawingId)?.toDomain() ?: ColoringProgress(drawingId = drawingId)

    fun observeAllProgress(): Flow<Map<String, ColoringProgress>> =
        dao.observeAllProgress().map { list ->
            list.associate { it.drawingId to it.toDomain() }
        }

    suspend fun saveProgress(progress: ColoringProgress) {
        dao.upsertProgress(progress.toEntity())
    }

    // ── Escritura ────────────────────────────────────────────────────────────

    /**
     * Marca el inicio de un dibujo (primera vez que se abre). Si ya existía
     * progreso previo (reanudando un dibujo a medias), no pisa [ColoringProgress.startedAt]
     * ni el resto de contadores — solo asegura que exista una fila.
     */
    suspend fun ensureStarted(drawingId: String) {
        val current = dao.getProgress(drawingId)
        if (current == null) {
            dao.upsertProgress(
                ColoringProgress(
                    drawingId = drawingId,
                    startedAt = System.currentTimeMillis()
                ).toEntity()
            )
        }
    }

    /**
     * Registra un toque **correcto**: agrega [regionId] al set de coloreadas
     * y suma un acierto. Si con esta región se completa el dibujo
     * ([totalRegions]), calcula y persiste las estrellas + [ColoringProgress.completedAt].
     *
     * Devuelve el progreso actualizado para que el ViewModel pueda decidir
     * si debe disparar la animación de finalización sin volver a leer Room.
     */
    suspend fun markRegionColored(
        drawingId:    String,
        regionId:     Int,
        totalRegions: Int
    ): ColoringProgress {
        val current = getProgress(drawingId)
        val updatedColored = current.coloredRegionIds + regionId
        val isNowComplete = updatedColored.size >= totalRegions

        val updated = current.copy(
            coloredRegionIds = updatedColored,
            correctAttempts  = current.correctAttempts + 1,
            completedAt      = if (isNowComplete) System.currentTimeMillis() else current.completedAt,
            starsEarned      = if (isNowComplete) starsFor(
                accuracyAfter(current.correctAttempts + 1, current.incorrectAttempts)
            ) else current.starsEarned,
            updatedAt        = System.currentTimeMillis()
        )

        dao.upsertProgress(updated.toEntity())
        return updated
    }

    /** Registra un toque **incorrecto** — solo suma al contador de errores. */
    suspend fun markIncorrectAttempt(drawingId: String): ColoringProgress {
        val current = getProgress(drawingId)
        val updated = current.copy(
            incorrectAttempts = current.incorrectAttempts + 1,
            updatedAt          = System.currentTimeMillis()
        )
        dao.upsertProgress(updated.toEntity())
        return updated
    }

    /** Reinicia el progreso de un dibujo (no borra el record). */
    suspend fun resetProgress(drawingId: String) {
        val current = getProgress(drawingId)
        if (current.bestStars > 0) {
            dao.upsertProgress(
                ColoringProgress(
                    drawingId = drawingId,
                    bestStars = current.bestStars,
                    startedAt = System.currentTimeMillis()
                ).toEntity()
            )
        } else {
            dao.clearProgress(drawingId)
        }
    }

    // ── Mappers privados ─────────────────────────────────────────────────────

    private fun accuracyAfter(correct: Int, incorrect: Int): Float {
        val total = correct + incorrect
        return if (total == 0) 1f else correct.toFloat() / total
    }

    private fun ColoringDrawingEntity.toDomain(): ColoringProgress = ColoringProgress(
        drawingId         = drawingId,
        coloredRegionIds  = decodeRegionIds(coloredRegionIdsRaw),
        correctAttempts   = correctAttempts,
        incorrectAttempts = incorrectAttempts,
        startedAt         = startedAt,
        completedAt       = completedAt,
        starsEarned       = starsEarned,
        updatedAt      = updatedAt,
        playTimeMillis = playTimeMillis,
        bestStars      = bestStars
    )

    private fun ColoringProgress.toEntity(): ColoringDrawingEntity = ColoringDrawingEntity(
        drawingId           = drawingId,
        coloredRegionIdsRaw = encodeRegionIds(coloredRegionIds),
        correctAttempts     = correctAttempts,
        incorrectAttempts   = incorrectAttempts,
        startedAt           = startedAt,
        completedAt         = completedAt,
        starsEarned         = starsEarned,
        updatedAt      = updatedAt,
        playTimeMillis = playTimeMillis,
        bestStars      = bestStars
    )

    private fun encodeRegionIds(ids: Set<Int>): String =
        ids.joinToString(",")

    private fun decodeRegionIds(raw: String): Set<Int> =
        if (raw.isBlank()) emptySet()
        else raw.split(",").mapNotNull { it.toIntOrNull() }.toSet()
}