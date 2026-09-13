package com.example.trazoatrazo.domain.model.colection

data class FigureProgress(
    val figureId: String,
    val variantId: String = FigureVariant.BASE.id,
    val starLevel: Int = 0,          // 0 = nunca obtenida
    val timesObtained: Int = 0,
    val firstObtainedAt: Long? = null,
    val lastObtainedAt: Long? = null,
    val isFavorite: Boolean = false
) {
    val isUnlocked: Boolean get() = starLevel > 0
    val isMastered: Boolean get() = starLevel >= MAX_STARS   // 5 ⭐ + borde dorado

    companion object {
        const val MAX_STARS = 5
    }
}
