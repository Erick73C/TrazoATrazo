package com.example.trazoatrazo.presentation.collectibles

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.trazoatrazo.data.AppUsagePreferences
import com.example.trazoatrazo.data.local.db.PixelArtDatabase
import com.example.trazoatrazo.data.local.repository.CollectionRepository
import com.example.trazoatrazo.domain.data.AchievementsPreferences
import com.example.trazoatrazo.domain.data.CoinRewardNotifier
import com.example.trazoatrazo.domain.data.CollectiblesEconomyPreferences
import com.example.trazoatrazo.domain.data.achievementsCatalog
import com.example.trazoatrazo.domain.data.boxesCatalogById
import com.example.trazoatrazo.domain.data.collectionsCatalog
import com.example.trazoatrazo.domain.data.figuresCatalogById
import com.example.trazoatrazo.domain.model.AchievementDefinition
import com.example.trazoatrazo.domain.model.AchievementMetric
import com.example.trazoatrazo.domain.model.AchievementReward
import com.example.trazoatrazo.domain.model.colection.CollectorLevel
import com.example.trazoatrazo.domain.model.colection.FigureProgress
import com.example.trazoatrazo.domain.model.colection.Rarity
import com.example.trazoatrazo.domain.model.colection.collectorLevels
import com.example.trazoatrazo.domain.model.colection.computeCollectorXp
import com.example.trazoatrazo.domain.model.colection.levelFor
import com.example.trazoatrazo.domain.model.colection.nextLevelFor
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ── Estado de UI ───────────────────────────────────────────────────────────

@Immutable
data class AchievementUiItem(
    val definition: AchievementDefinition,
    val current: Int,
    val isUnlocked: Boolean
) {
    /** Progreso mostrado, sin pasarse de la meta (ej. 12/10 se muestra 10/10). */
    val shownCurrent: Int get() = current.coerceAtMost(definition.target)
    val progressFraction: Float
        get() = (shownCurrent.toFloat() / definition.target).coerceIn(0f, 1f)
}

@Immutable
data class CollectorUiState(
    val level: CollectorLevel,
    val nextLevel: CollectorLevel?,   // null = nivel máximo
    val xp: Int
) {
    val xpIntoLevel: Int get() = xp - level.xpRequired
    /** XP que separa este nivel del siguiente, o null en el nivel máximo. */
    val xpToNext: Int? get() = nextLevel?.let { it.xpRequired - level.xpRequired }
    val progressFraction: Float
        get() = xpToNext?.let { (xpIntoLevel.toFloat() / it).coerceIn(0f, 1f) } ?: 1f
}

@Immutable
data class AchievementsUiState(
    val achievements: List<AchievementUiItem> = emptyList(),
    val collector: CollectorUiState = CollectorUiState(collectorLevels.first(), nextLevelFor(0), 0),
    val isLoading: Boolean = true
) {
    val unlockedCount: Int get() = achievements.count { it.isUnlocked }
}

// ── ViewModel ──────────────────────────────────────────────────────────────

/**
 * Calcula progreso de logros y nivel de coleccionista, y entrega las
 * recompensas automáticamente al cumplirse.
 *
 * Es una sola instancia compartida creada en `AppNavigation` (arranque
 * Eagerly): la evaluación corre mientras la app está abierta, no solo
 * cuando se ve la pantalla de logros.
 */
class AchievementsViewModel(application: Application) : AndroidViewModel(application) {

    private val achievementsPrefs = AchievementsPreferences(application)
    private val economyPrefs      = CollectiblesEconomyPreferences(application)
    private val usagePrefs        = AppUsagePreferences(application)
    private val collectionRepository = CollectionRepository(
        PixelArtDatabase.getInstance(application).figureInventoryDao()
    )

    /** Todo lo necesario para evaluar, en una sola foto consistente. */
    private data class Snapshot(
        val figures:     Map<String, FigureProgress>,
        val counters:    Map<AchievementMetric, Int>,
        val daysOpened:  Int,
        val unlockedIds: Set<String>
    )

    private val snapshot: StateFlow<Snapshot?> = combine(
        collectionRepository.observeAllProgress(),
        achievementsPrefs.getCountersFlow(),
        usagePrefs.getDaysOpenedCountFlow(),
        achievementsPrefs.getUnlockedIdsFlow()
    ) { figures, counters, days, unlocked -> Snapshot(figures, counters, days, unlocked) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val uiState: StateFlow<AchievementsUiState> = snapshot
        .filterNotNull()
        .map { buildUiState(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, AchievementsUiState())

    init {
        // Motor de recompensas: evalúa en cada cambio de la foto.
        viewModelScope.launch {
            snapshot.filterNotNull().collect { evaluate(it) }
        }
    }

    // ── Cálculo de métricas ────────────────────────────────────────────────

    private fun metricValues(s: Snapshot): Map<AchievementMetric, Int> {
        val unlocked = s.figures.values.filter { it.isUnlocked }
        val unlockedFigureIds = unlocked.map { it.figureId }.toSet()
        val completedCollections = collectionsCatalog.count { c ->
            c.figureIds.isNotEmpty() && c.figureIds.all { it in unlockedFigureIds }
        }
        val derived = mapOf(
            AchievementMetric.FIGURES_OBTAINED to unlockedFigureIds.size,
            AchievementMetric.STARS_TOTAL to unlocked.sumOf { it.starLevel },
            AchievementMetric.COLLECTIONS_COMPLETED to completedCollections,
            AchievementMetric.LEGENDARY_OBTAINED to unlockedFigureIds.count {
                figuresCatalogById[it]?.rarity == Rarity.LEGENDARIA
            },
            AchievementMetric.STREAK_DAYS to s.daysOpened
        )
        // Las métricas de evento vienen de los contadores; las derivables ganan si hay choque.
        return s.counters + derived
    }

    private fun xpOf(s: Snapshot): Int = computeCollectorXp(
        progress = s.figures.values,
        figuresById = figuresCatalogById,
        completedCollections = metricValues(s)[AchievementMetric.COLLECTIONS_COMPLETED] ?: 0
    )

    private fun buildUiState(s: Snapshot): AchievementsUiState {
        val values = metricValues(s)
        val xp = xpOf(s)
        return AchievementsUiState(
            achievements = achievementsCatalog.map { a ->
                AchievementUiItem(
                    definition = a,
                    current    = values[a.metric] ?: 0,
                    isUnlocked = a.id in s.unlockedIds
                )
            },
            collector = CollectorUiState(levelFor(xp), nextLevelFor(xp), xp),
            isLoading = false
        )
    }

    // ── Motor de recompensas ───────────────────────────────────────────────

    /**
     * Desbloquea y paga logros y niveles pendientes. `markUnlocked` /
     * `markLevelRewarded` son atómicos y se llaman ANTES de pagar, así
     * que ninguna recompensa se entrega dos veces.
     *
     * Los avisos se agrupan: si se cumplen varios a la vez (por ejemplo,
     * usuarios con progreso previo), sale un solo mensaje resumen.
     */
    private suspend fun evaluate(s: Snapshot) {
        val values = metricValues(s)
        val messages = mutableListOf<String>()

        achievementsCatalog
            .filter { it.id !in s.unlockedIds && (values[it.metric] ?: 0) >= it.target }
            .forEach { a ->
                if (achievementsPrefs.markUnlocked(a.id)) {
                    grant(a.reward)
                    messages += "🏆 ${a.title}${rewardSummary(a.reward)}"
                }
            }

        val xp = xpOf(s)
        collectorLevels
            .filter { it.level > 1 && xp >= it.xpRequired }
            .sortedBy { it.level }
            .forEach { lvl ->
                if (achievementsPrefs.markLevelRewarded(lvl.level)) {
                    grant(lvl.reward)
                    messages += "⭐ Nivel ${lvl.level}: ${lvl.title}${rewardSummary(lvl.reward)}"
                }
            }

        when (messages.size) {
            0    -> Unit
            1    -> CoinRewardNotifier.notifyMessage(messages.first())
            else -> CoinRewardNotifier.notifyMessage("🏆 ¡${messages.size} logros y recompensas nuevas!")
        }
    }

    private suspend fun grant(reward: AchievementReward) {
        if (reward.coins > 0) economyPrefs.addCoins(reward.coins)
        reward.boxId?.let { economyPrefs.addBox(it) }
        reward.figureId?.let { collectionRepository.registerFigureObtained(it) }
        // reward.themeId: se entrega en la v5.6
    }

    /** Texto corto de lo ganado, ej. " · +50 🪙 · 📦 Caja básica · Gato negro". */
    private fun rewardSummary(r: AchievementReward): String = buildString {
        if (r.coins > 0) append(" · +${r.coins} 🪙")
        r.boxId?.let { append(" · ${boxesCatalogById[it]?.let { b -> "${b.emoji} ${b.name}" } ?: "📦 Caja"}") }
        r.figureId?.let { append(" · ${figuresCatalogById[it]?.name ?: "Figura nueva"}") }
    }
}