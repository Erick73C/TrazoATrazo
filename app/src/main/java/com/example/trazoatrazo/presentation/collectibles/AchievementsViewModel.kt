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
import com.example.trazoatrazo.domain.data.PersonalizationPreferences
import com.example.trazoatrazo.domain.data.achievementsCatalog
import com.example.trazoatrazo.domain.data.achievementsCatalogById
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
import com.example.trazoatrazo.ui.skin.uiSkinFromId
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Estado de UI

enum class AchievementStatus { LOCKED, CLAIMABLE, CLAIMED }

@Immutable
data class AchievementUiItem(
    val definition: AchievementDefinition,
    val current: Int,
    val status: AchievementStatus
) {
    val isClaimable: Boolean get() = status == AchievementStatus.CLAIMABLE
    val isClaimed: Boolean get() = status == AchievementStatus.CLAIMED

    /** Progreso mostrado, sin pasarse de la meta (ej. 12/10 se muestra 10/10). */
    val shownCurrent: Int get() = current.coerceAtMost(definition.target)
    val progressFraction: Float
        get() = (shownCurrent.toFloat() / definition.target).coerceIn(0f, 1f)
}

@Immutable
data class CollectorUiState(
    val level: CollectorLevel,
    val nextLevel: CollectorLevel?,   // null = nivel máximo
    val xp: Int,
    /** Niveles alcanzados cuyo premio aún no se reclama, de menor a mayor. */
    val claimableLevels: List<CollectorLevel> = emptyList()
) {
    val xpIntoLevel: Int get() = xp - level.xpRequired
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
    val claimedCount: Int get() = achievements.count { it.isClaimed }
    /** Logros + niveles con premio listo para reclamar (para el indicador de la estantería). */
    val claimableCount: Int get() = achievements.count { it.isClaimable } + collector.claimableLevels.size
}

// ── ViewModel ──────────────────────────────────────────────────────────────

/**
 * Calcula progreso de logros y nivel de coleccionista. Las recompensas NO se
 * pagan solas: el usuario las reclama con [claimAchievement] / [claimLevel],
 * y cada reclamo se valida contra el progreso real antes de pagar.
 */
class AchievementsViewModel(application: Application) : AndroidViewModel(application) {

    private val achievementsPrefs    = AchievementsPreferences(application)
    private val economyPrefs         = CollectiblesEconomyPreferences(application)
    private val personalizationPrefs = PersonalizationPreferences(application)
    private val usagePrefs           = AppUsagePreferences(application)
    private val collectionRepository = CollectionRepository(
        PixelArtDatabase.getInstance(application).figureInventoryDao()
    )

    private data class Snapshot(
        val figures:       Map<String, FigureProgress>,
        val counters:      Map<AchievementMetric, Int>,
        val daysOpened:    Int,
        val claimedIds:    Set<String>,
        val claimedLevels: Set<Int>
    )

    private val snapshot: StateFlow<Snapshot?> = combine(
        collectionRepository.observeAllProgress(),
        achievementsPrefs.getCountersFlow(),
        usagePrefs.getDaysOpenedCountFlow(),
        achievementsPrefs.getClaimedIdsFlow(),
        achievementsPrefs.getClaimedLevelsFlow()
    ) { figures, counters, days, claimed, claimedLevels ->
        Snapshot(figures, counters, days, claimed, claimedLevels)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val uiState: StateFlow<AchievementsUiState> = snapshot
        .filterNotNull()
        .map { buildUiState(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, AchievementsUiState())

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
            AchievementMetric.STREAK_DAYS to s.daysOpened,
            AchievementMetric.FIGURES_MASTERED to
                    unlocked.filter { it.isMastered }.map { it.figureId }.toSet().size,
            AchievementMetric.SEASONAL_FIGURES_OBTAINED to unlockedFigureIds.count {
                figuresCatalogById[it]?.seasonYear != null
            },
            AchievementMetric.SEASONAL_COLLECTIONS_COMPLETED to collectionsCatalog.count { c ->
                c.isTemporary && c.figureIds.isNotEmpty() && c.figureIds.all { it in unlockedFigureIds }
            }
        )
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
                val current = values[a.metric] ?: 0
                AchievementUiItem(
                    definition = a,
                    current    = current,
                    status = when {
                        a.id in s.claimedIds -> AchievementStatus.CLAIMED
                        current >= a.target  -> AchievementStatus.CLAIMABLE
                        else                 -> AchievementStatus.LOCKED
                    }
                )
            },
            collector = CollectorUiState(
                level = levelFor(xp),
                nextLevel = nextLevelFor(xp),
                xp = xp,
                claimableLevels = collectorLevels
                    .filter { it.level > 1 && xp >= it.xpRequired && it.level !in s.claimedLevels }
                    .sortedBy { it.level }
            ),
            isLoading = false
        )
    }

    // ── Reclamar ───────────────────────────────────────────────────────────

    /**
     * Reclama la recompensa de [id]. Se valida contra el progreso actual y
     * `markClaimed` es atómico y va ANTES de pagar: un doble toque no cobra dos veces.
     */
    fun claimAchievement(id: String) {
        val a = achievementsCatalogById[id] ?: return
        viewModelScope.launch {
            val s = snapshot.value ?: return@launch
            if (id in s.claimedIds) return@launch
            if ((metricValues(s)[a.metric] ?: 0) < a.target) return@launch
            if (achievementsPrefs.markClaimed(id)) {
                grant(a.reward)
                CoinRewardNotifier.notifyMessage("🏆 ${a.title}${rewardSummary(a.reward)}")
            }
        }
    }

    /** Reclama la recompensa del nivel [level] (mismas garantías que [claimAchievement]). */
    fun claimLevel(level: Int) {
        val lvl = collectorLevels.firstOrNull { it.level == level && it.level > 1 } ?: return
        viewModelScope.launch {
            val s = snapshot.value ?: return@launch
            if (level in s.claimedLevels) return@launch
            if (xpOf(s) < lvl.xpRequired) return@launch
            if (achievementsPrefs.markLevelClaimed(level)) {
                grant(lvl.reward)
                CoinRewardNotifier.notifyMessage("⭐ Nivel ${lvl.level}: ${lvl.title}${rewardSummary(lvl.reward)}")
            }
        }
    }

    private suspend fun grant(reward: AchievementReward) {
        if (reward.coins > 0) economyPrefs.addCoins(reward.coins)
        reward.boxId?.let { economyPrefs.addBox(it) }
        reward.figureId?.let { collectionRepository.registerFigureObtained(it) }
        reward.themeId?.let { personalizationPrefs.unlockSkin(it) }
    }

    /** Texto corto de lo ganado, ej. " · +50 🪙 · 📦 Caja básica · 🎭 Capybara". */
    private fun rewardSummary(r: AchievementReward): String = buildString {
        if (r.coins > 0) append(" · +${r.coins} 🪙")
        r.boxId?.let { append(" · ${boxesCatalogById[it]?.let { b -> "${b.emoji} ${b.name}" } ?: "📦 Caja"}") }
        r.figureId?.let { append(" · ${figuresCatalogById[it]?.name ?: "Figura nueva"}") }
        r.themeId?.let { append(" · 🎭 ${uiSkinFromId(it).displayName}") }
    }
}