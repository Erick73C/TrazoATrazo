package com.example.trazoatrazo.data.local.repository

import com.example.trazoatrazo.data.local.dao.FigureInventoryDao
import com.example.trazoatrazo.domain.model.colection.FigureProgress
import com.example.trazoatrazo.data.local.entity.FigureInventoryEntity
import com.example.trazoatrazo.domain.model.colection.FigureVariant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Capa entre el [FigureInventoryDao] y el ViewModel — mismo rol que
 * [ColoringRepository],  la mecánica
 * de duplicados/estrellas (obtener una figura por primera vez la desbloquea
 * en 1⭐; obtenerla de nuevo suma una estrella hasta [FigureProgress.MAX_STARS]).
 *
 * Es la ÚNICA puerta de entrada para "otorgar una figura al usuario" —
 * tanto la apertura de cajas (fase de cajas) como el hook de dibujo
 * completado (fase de tienda) deben llamar a [registerFigureObtained] en
 * vez de escribir directo a Room, para que la regla de estrellas viva en
 * un solo lugar.
 */
class CollectionRepository(private val dao: FigureInventoryDao) {

    /**
     * Resultado de otorgar una figura — le da al ViewModel toda la
     * información que necesita para decidir qué animación/feedback mostrar,
     * sin tener que volver a comparar el progreso antes/después por su cuenta.
     */
    data class ObtainResult(
        val progress:            FigureProgress,   // progreso que cambió (la base o la variante)
        val wasNewFigure:        Boolean,
        val justMastered:        Boolean,          // la base llegó a MAX_STARS en esta llamada
        val unlockedVariant:     FigureVariant? = null, // variante desbloqueada en esta llamada
        val feedsVariant:        Boolean = false,  // el duplicado fue a la variante (la base ya era maestra)
        val variantJustMastered: Boolean = false   // la variante llegó a MAX_STARS en esta llamada
    )

    // ── Lectura ──────────────────────────────────────────────────────────────

    /**
     * Progreso de TODAS las figuras/variantes obtenidas, de forma reactiva.
     * La clave del mapa combina figureId+variantId ("figure_girasol:base")
     * porque la misma figura puede tener progreso independiente por variante
     * (ver [FigureVariant]) — evita que dos entradas distintas colisionen.
     */
    fun observeAllProgress(): Flow<Map<String, FigureProgress>> =
        dao.observeAll().map { list ->
            list.associate { entity -> entity.key() to entity.toDomain() }
        }

    /**
     * Progreso puntual (no reactivo) de una figura+variante específica.
     * Si nunca se obtuvo, devuelve un [FigureProgress] "vacío" (starLevel = 0)
     * en vez de null — mismo criterio que [ColoringRepository.getProgress].
     */
    suspend fun getProgress(
        figureId:  String,
        variantId: String = FigureVariant.BASE.id
    ): FigureProgress =
        dao.getByKey(figureId, variantId)?.toDomain()
            ?: FigureProgress(figureId = figureId, variantId = variantId)

    // ── Escritura ────────────────────────────────────────────────────────────

    /**
     * Registra que el usuario obtuvo [figureId] (en su variante [variantId]).
     *
     * - Primera vez → [FigureProgress.starLevel] pasa de 0 a 1 (se desbloquea).
     * - Ya la tenía → suma 1⭐ hasta [FigureProgress.MAX_STARS]; si ya estaba
     *   al máximo, el duplicado solo actualiza [FigureProgress.timesObtained]
     *   y [FigureProgress.lastObtainedAt] .
     */
    suspend fun registerFigureObtained(
        figureId:  String,
        variantId: String = FigureVariant.BASE.id
    ): ObtainResult {
        val now = System.currentTimeMillis()

        // Duplicado de una figura ya maestra → alimenta su variante Rainbow (1⭐ → 5⭐).
        if (variantId == FigureVariant.BASE.id &&
            getProgress(figureId, FigureVariant.BASE.id).isMastered
        ) {
            val rainbow = getProgress(figureId, FigureVariant.RAINBOW.id)
            val updated = rainbow.copy(
                // coerceAtLeast(1): por si la fila Rainbow aún no existía (ver syncVariantUnlocks)
                starLevel = (rainbow.starLevel.coerceAtLeast(1) + 1).coerceAtMost(FigureProgress.MAX_STARS),
                timesObtained = rainbow.timesObtained + 1,
                firstObtainedAt = rainbow.firstObtainedAt ?: now,
                lastObtainedAt = now
            )
            dao.upsert(updated.toEntity())
            return ObtainResult(
                progress = updated,
                wasNewFigure = false,
                justMastered = false,
                feedsVariant = true,
                variantJustMastered = !rainbow.isMastered && updated.isMastered
            )
        }

        // Camino normal (igual que antes)
        val current = getProgress(figureId, variantId)
        val wasNewFigure = !current.isUnlocked

        val updated = current.copy(
            starLevel = (current.starLevel + 1).coerceAtMost(FigureProgress.MAX_STARS),
            timesObtained = current.timesObtained + 1,
            firstObtainedAt = current.firstObtainedAt ?: now,
            lastObtainedAt = now
        )
        dao.upsert(updated.toEntity())

        val justMastered = !current.isMastered && updated.isMastered

        // Al alcanzar la maestría de la base se desbloquea Rainbow con 1⭐.
        var unlockedVariant: FigureVariant? = null
        if (justMastered && variantId == FigureVariant.BASE.id) {
            val rainbow = getProgress(figureId, FigureVariant.RAINBOW.id)
            if (!rainbow.isUnlocked) {
                dao.upsert(
                    rainbow.copy(starLevel = 1, firstObtainedAt = now, lastObtainedAt = now).toEntity()
                )
                unlockedVariant = FigureVariant.RAINBOW
            }
        }

        return ObtainResult(
            progress = updated,
            wasNewFigure = wasNewFigure,
            justMastered = justMastered,
            unlockedVariant = unlockedVariant
        )
    }

    /** Marca/desmarca una figura como favorita — no afecta estrellas ni conteo. */
    suspend fun toggleFavorite(
        figureId:  String,
        variantId: String = FigureVariant.BASE.id
    ) {
        val current = getProgress(figureId, variantId)
        dao.upsert(current.copy(isFavorite = !current.isFavorite).toEntity())
    }

    /**
     * Crea la variante Rainbow (1⭐) de toda figura base que ya esté en maestría y
     * aún no la tenga — cubre a quienes llegaron a 5⭐ antes de existir las variantes.
     * Es idempotente: se puede llamar en cada arranque.
     */
    suspend fun syncVariantUnlocks() {
        val all = dao.getAll()
        val withRainbow = all.filter { it.variantId == FigureVariant.RAINBOW.id }.map { it.figureId }.toSet()
        val now = System.currentTimeMillis()
        all.filter {
            it.variantId == FigureVariant.BASE.id &&
                    it.starLevel >= FigureProgress.MAX_STARS &&
                    it.figureId !in withRainbow
        }.forEach {
            dao.upsert(
                FigureInventoryEntity(
                    figureId = it.figureId, variantId = FigureVariant.RAINBOW.id,
                    starLevel = 1, timesObtained = 0,
                    firstObtainedAt = now, lastObtainedAt = now
                )
            )
        }
    }

    // ── Mappers privados ─────────────────────────────────────────────────────

    private fun FigureInventoryEntity.key(): String = "$figureId:$variantId"

    private fun FigureInventoryEntity.toDomain(): FigureProgress = FigureProgress(
        figureId        = figureId,
        variantId       = variantId,
        starLevel       = starLevel,
        timesObtained   = timesObtained,
        firstObtainedAt = firstObtainedAt,
        lastObtainedAt  = lastObtainedAt,
        isFavorite      = isFavorite
    )

    private fun FigureProgress.toEntity(): FigureInventoryEntity = FigureInventoryEntity(
        figureId        = figureId,
        variantId       = variantId,
        starLevel       = starLevel,
        timesObtained   = timesObtained,
        firstObtainedAt = firstObtainedAt ?: System.currentTimeMillis(),
        lastObtainedAt  = lastObtainedAt ?: System.currentTimeMillis(),
        isFavorite      = isFavorite
    )
}