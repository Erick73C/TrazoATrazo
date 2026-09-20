package com.example.trazoatrazo.presentation.collectibles

import com.example.trazoatrazo.domain.model.colection.CollectionDefinition
import com.example.trazoatrazo.domain.model.colection.FigureDefinition
import com.example.trazoatrazo.domain.model.colection.FigureProgress

data class FigureUiItem(
    val figure: FigureDefinition,
    val progress: FigureProgress
) {
    val isUnlocked: Boolean get() = progress.isUnlocked
}

data class CollectionUiItem(
    val collection: CollectionDefinition,
    val figures: List<FigureUiItem>
) {
    val unlockedCount: Int get() = figures.count { it.isUnlocked }
    val totalCount: Int get() = figures.size
    val isCompleted: Boolean get() = unlockedCount == totalCount
}

data class CollectionListUiState(
    val collections: List<CollectionUiItem> = emptyList(),
    val isLoading: Boolean = true
)
