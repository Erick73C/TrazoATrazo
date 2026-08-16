package com.example.trazoatrazo.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.trazoatrazo.data.local.entity.ColoringDrawingEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO de progreso de dibujos para colorear.
 *
 * Mucho más simple que [PixelDrawingDao] porque no hay relación con una
 * tabla de trazos — cada fila es autocontenida (ver comentario en
 * [ColoringDrawingEntity]), así que no se necesita `@Transaction` ni
 * `@Relation` en ningún punto.
 */
@Dao
interface ColoringDrawingDao {

    /**
     * Inserta o actualiza el progreso de un dibujo.
     * @Upsert es seguro aquí (a diferencia del pixel editor) porque
     * [ColoringDrawingEntity.drawingId] no es autoGenerate — mismo id
     * siempre apunta a la misma fila, sin ambigüedad entre insert/update.
     */
    @Upsert
    suspend fun upsertProgress(progress: ColoringDrawingEntity)

    /**
     * Progreso de UN dibujo específico, de forma reactiva.
     * Es lo que consume `ColoringEditorScreen` mientras el usuario colorea.
     */
    @Query("SELECT * FROM coloring_progress WHERE drawingId = :drawingId")
    fun observeProgress(drawingId: String): Flow<ColoringDrawingEntity?>

    /**
     * Versión puntual (no reactiva) — útil para leer el progreso una sola
     * vez, por ejemplo al calcular si un [com.example.trazoatrazo.domain.model.ColoringDrawing]
     * con `requiredPreviousId` ya puede desbloquearse.
     */
    @Query("SELECT * FROM coloring_progress WHERE drawingId = :drawingId")
    suspend fun getProgress(drawingId: String): ColoringDrawingEntity?

    /**
     * Progreso de TODOS los dibujos — usado por `ColoringListScreen` para
     * mostrar el estado (sin empezar / en progreso / completado + estrellas)
     * de cada tarjeta en el catálogo sin hacer una query por item.
     */
    @Query("SELECT * FROM coloring_progress")
    fun observeAllProgress(): Flow<List<ColoringDrawingEntity>>

    /**
     * Borra el progreso de un dibujo — permite "reiniciar" un dibujo ya
     * empezado o completado sin tocar el catálogo estático.
     */
    @Query("DELETE FROM coloring_progress WHERE drawingId = :drawingId")
    suspend fun clearProgress(drawingId: String)
}