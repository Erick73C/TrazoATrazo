package com.example.trazoatrazo.domain.model.colection

import androidx.compose.runtime.Immutable
import com.example.trazoatrazo.domain.model.AchievementReward

/** Nivel de coleccionista. [xpRequired] es la XP total necesaria para alcanzarlo. */
@Immutable
data class CollectorLevel(
    val level: Int,
    val title: String,
    val emoji: String,
    val xpRequired: Int,
    val reward: AchievementReward
)

/** Niveles ordenados por [CollectorLevel.xpRequired]. El nivel 1 no da premio. */
val collectorLevels: List<CollectorLevel> = listOf(
    CollectorLevel(1, "Aprendiz",         "🖍️", 0,   AchievementReward()),
    CollectorLevel(2, "Dibujante",        "✏️", 50,   AchievementReward(coins = 50, themeId = "capybara")),
    CollectorLevel(3, "Ilustrador",       "🎨", 100,  AchievementReward(boxId = "box_basic_free", themeId = "frog")),
    CollectorLevel(4, "Artista",          "🖌️", 350,  AchievementReward(figureId = "figure_cat_black", themeId = "cat_dog")),
    CollectorLevel(5, "Maestro del trazo","🏆", 650, AchievementReward(figureId = "figure_harley", boxId = "box_premium_coins")),
    CollectorLevel(6, "Leyenda",          "✨", 1080, AchievementReward(coins = 300, themeId = "heart_pepe"))
)

/** Nivel correspondiente a [xp] (siempre existe: el primero requiere 0). */
fun levelFor(xp: Int): CollectorLevel =
    collectorLevels.last { xp >= it.xpRequired }

/** Siguiente nivel, o null si ya está en el máximo. */
fun nextLevelFor(xp: Int): CollectorLevel? =
    collectorLevels.firstOrNull { it.xpRequired > xp }

private const val XP_PER_EXTRA_STAR = 5
private const val XP_PER_COMPLETED_COLLECTION = 50

private fun xpForRarity(rarity: Rarity): Int = when (rarity) {
    Rarity.COMUN      -> 10
    Rarity.RARA       -> 15
    Rarity.EPICA      -> 40
    Rarity.LEGENDARIA -> 100
}

/**
 * XP total del coleccionista. Función pura: se recalcula siempre desde el
 * inventario, por eso nunca se guarda ni se desincroniza.
 *
 * - Cada figura desbloqueada (variante base) da XP según su rareza.
 * - Cada estrella por encima de la primera da [XP_PER_EXTRA_STAR].
 * - Cada colección completa da [XP_PER_COMPLETED_COLLECTION].
 */
fun computeCollectorXp(
    progress: Collection<FigureProgress>,
    figuresById: Map<String, FigureDefinition>,
    completedCollections: Int
): Int {
    var xp = completedCollections * XP_PER_COMPLETED_COLLECTION
    progress.filter { it.isUnlocked }.forEach { p ->
        if (p.variantId == FigureVariant.BASE.id) {
            figuresById[p.figureId]?.let { xp += xpForRarity(it.rarity) }
        }
        xp += (p.starLevel - 1).coerceAtLeast(0) * XP_PER_EXTRA_STAR
    }
    return xp
}