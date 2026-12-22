package com.example.trazoatrazo.domain.model

import androidx.compose.runtime.Immutable

/**
 * Qué se mide para un logro. Las métricas "derivables" se calculan desde
 * datos ya persistidos (inventario, racha); las de evento se cuentan en
 * [com.example.trazoatrazo.data.AchievementsPreferences].
 */
enum class AchievementMetric {
    // Derivables
    FIGURES_OBTAINED,        // figuras distintas desbloqueadas
    STARS_TOTAL,             // suma de estrellas de todas las figuras
    COLLECTIONS_COMPLETED,   // colecciones con todas sus figuras
    LEGENDARY_OBTAINED,      // figuras legendarias desbloqueadas
    STREAK_DAYS,             // días distintos de racha
    // De evento (contador)
    BOXES_OPENED,
    COLORINGS_COMPLETED,
    DRAWINGS_SAVED,
    FIGURES_MASTERED,              // figuras distintas con maestría (5⭐)
    SEASONAL_FIGURES_OBTAINED,     // figuras de temporada desbloqueadas
    SEASONAL_COLLECTIONS_COMPLETED,// colecciones temporales completadas
}

/**
 * Recompensa de un logro o de un nivel. Todos los campos son opcionales
 * y se pueden combinar. [themeId] queda sin uso hasta la v5.6.
 */
@Immutable
data class AchievementReward(
    val coins: Int = 0,
    val boxId: String? = null,
    val figureId: String? = null,
    val themeId: String? = null
)

@Immutable
data class AchievementDefinition(
    val id: String,                 // estable: se guarda en DataStore
    val title: String,
    val description: String,
    val emoji: String,
    val metric: AchievementMetric,
    val target: Int,
    val reward: AchievementReward
)