package com.example.trazoatrazo.ui.skin

import com.example.trazoatrazo.domain.data.achievementsCatalog
import com.example.trazoatrazo.domain.model.colection.collectorLevels

/** Super Temas disponibles en la galería, en orden de aparición (DEFAULT primero). */
val superThemes: List<UiSkin> = UiSkin.entries.toList()

/** El skin DEFAULT siempre está disponible; el resto se desbloquea por recompensa. */
fun isAlwaysUnlocked(skin: UiSkin): Boolean = skin == UiSkin.DEFAULT

/**
 * Texto de "cómo se desbloquea" [skin]. Se deduce de las recompensas
 * (`themeId` de niveles y logros), así que la fuente de verdad es una sola.
 */
fun unlockHintFor(skin: UiSkin): String {
    if (isAlwaysUnlocked(skin)) return "Incluido"
    collectorLevels.firstOrNull { it.reward.themeId == skin.id }
        ?.let { return "Llega al nivel ${it.level} · ${it.title}" }
    achievementsCatalog.firstOrNull { it.reward.themeId == skin.id }
        ?.let { return "Logro: ${it.title}" }
    return "Próximamente"
}