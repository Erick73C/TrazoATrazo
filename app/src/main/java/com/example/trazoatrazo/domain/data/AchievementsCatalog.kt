package com.example.trazoatrazo.domain.data

import com.example.trazoatrazo.domain.model.AchievementDefinition
import com.example.trazoatrazo.domain.model.AchievementMetric.*
import com.example.trazoatrazo.domain.model.AchievementReward

/**
 * Clase donde se declaran todos los logros de la app
 */
val achievementsCatalog: List<AchievementDefinition> = listOf(

    // ── Figuras ──────────────────────────────────────────────────────────
    AchievementDefinition("ach_first_figure", "Primera figura", "Consigue tu primera figura.",
        "🌱", FIGURES_OBTAINED, 1, AchievementReward(coins = 20)
    ),
    AchievementDefinition("ach_figures_5", "Coleccionista I", "Desbloquea 5 figuras distintas.",
        "📚", FIGURES_OBTAINED, 5, AchievementReward(boxId = basicFreeBox.id)),
    AchievementDefinition("ach_figures_all", "Colección al día", "Desbloquea todas las figuras.",
        "🌟", FIGURES_OBTAINED, permanentFiguresCatalog.size,
        AchievementReward(coins = 100, boxId = premiumCoinBox.id)),
    AchievementDefinition("ach_first_legendary", "Legendario", "Consigue una figura legendaria.",
        "👑", LEGENDARY_OBTAINED, 1, AchievementReward(coins = 100)),

    // ── Estrellas y colecciones ──────────────────────────────────────────
    AchievementDefinition("ach_stars_10", "Extrellas", "Suma 10 estrellas entre todas tus figuras.",
        "⭐", STARS_TOTAL, 10, AchievementReward(coins = 30)),
    AchievementDefinition("ach_stars_25", "Constelación", "Suma 25 estrellas entre todas tus figuras.",
        "🌌", STARS_TOTAL, 25, AchievementReward(boxId = premiumCoinBox.id)),
    AchievementDefinition("ach_first_collection", "Colección completa", "Completa una colección.",
        "🏅", COLLECTIONS_COMPLETED, 1, AchievementReward(coins = 150, boxId = premiumCoinBox.id)),

    // ── Racha ────────────────────────────────────────────────────────────
    AchievementDefinition("ach_streak_3", "Constante", "Abre la app 3 días distintos.",
        "🔥", STREAK_DAYS, 3, AchievementReward(coins = 20)),
    AchievementDefinition("ach_streak_7", "Una semana", "Abre la app 7 días distintos.",
        "📅", STREAK_DAYS, 7, AchievementReward(boxId = basicFreeBox.id, themeId = "facepalm")),
    AchievementDefinition("ach_streak_30", "Ya un mes", "Abre la app 30 días distintos.",
        "🗓️", STREAK_DAYS, 30, AchievementReward(coins = 100, boxId = premiumCoinBox.id)),
    AchievementDefinition("ach_streak_40", "Un poco mas que un mes", "Abre la app 40 días distintos.",
        "🗓️", STREAK_DAYS, 40, AchievementReward(coins = 130, boxId = premiumCoinBox.id)),
    AchievementDefinition("ach_streak_50", "50 dias :O", "Abre la app 50 días distintos.",
        "🗓️", STREAK_DAYS, 50, AchievementReward(coins = 150, boxId = premiumCoinBox.id)),
    AchievementDefinition("ach_streak_100", "100 DIAS EN LA APP :O", "Abre la app 30 días distintos.",
        "🗓️", STREAK_DAYS, 100, AchievementReward(coins = 100, boxId = premiumCoinBox.id)),

    // ── Cajas ────────────────────────────────────────────────────────────
    AchievementDefinition("ach_boxes_1", "Primera caja", "Abre tu primera caja.",
        "📦", BOXES_OPENED, 1, AchievementReward(coins = 10)),
    AchievementDefinition("ach_boxes_10", "Abrecajas", "Abre 10 cajas.",
        "🎁", BOXES_OPENED, 10, AchievementReward(coins = 50)),
    AchievementDefinition("ach_boxes_25", "Maestro de cajas", "Abre 25 cajas.",
        "🎉", BOXES_OPENED, 25, AchievementReward(boxId = premiumCoinBox.id)),
    AchievementDefinition("ach_boxes_50", "Mestro de las cajas", "Abre un total de 50 cajas.",
        "🎁", BOXES_OPENED, 50, AchievementReward(coins = 150)),

    // ── Maestría ─────────────────────────────────────────────────────────
    AchievementDefinition("ach_mastery_1", "Maestría", "Lleva una figura a 5⭐.",
        "🥇", FIGURES_MASTERED, 1, AchievementReward(coins = 50)),
    AchievementDefinition("ach_mastery_3", "Maestro de figuras", "Lleva 3 figuras distintas a 5⭐.",
        "🏅", FIGURES_MASTERED, 3, AchievementReward(boxId = premiumCoinBox.id)),
    AchievementDefinition("ach_mastery_5", "Gran maestro", "Lleva 5 figuras distintas a 5⭐.",
        "👑", FIGURES_MASTERED, 5, AchievementReward(coins = 200, boxId = premiumCoinBox.id)),

    // ── Temporada ────────────────────────────────────────────────────────
    AchievementDefinition("ach_seasonal_1", "Espíritu de temporada", "Consigue una figura de una colección de temporada.",
        "🎄", SEASONAL_FIGURES_OBTAINED, 1, AchievementReward(coins = 30)),
    AchievementDefinition("ach_seasonal_complete", "Coleccionista de temporada", "Completa una colección de temporada.",
        "🎁", SEASONAL_COLLECTIONS_COMPLETED, 1, AchievementReward(coins = 150, boxId = premiumCoinBox.id)),

    // ── Creatividad ──────────────────────────────────────────────────────
    AchievementDefinition("ach_coloring_1", "A todo color", "Completa tu primer dibujo para colorear.",
        "🖍️", COLORINGS_COMPLETED, 1, AchievementReward(coins = 20)),
    AchievementDefinition("ach_coloring_5", "Colorista", "Completa 5 dibujos para colorear.",
        "🎨", COLORINGS_COMPLETED, 5, AchievementReward(boxId = basicFreeBox.id)),
    AchievementDefinition("ach_draw_1", "Mi primer pixel art", "Guarda tu primer dibujo en el editor.",
        "🟦", DRAWINGS_SAVED, 1, AchievementReward(coins = 10)),
    AchievementDefinition("ach_draw_5", "Pixel art", "Guarda 5 dibujos en el editor.",
        "🖼️", DRAWINGS_SAVED, 5, AchievementReward(coins = 30))
)

val achievementsCatalogById: Map<String, AchievementDefinition> by lazy {
    achievementsCatalog.associateBy { it.id }
}