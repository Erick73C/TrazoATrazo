package com.example.trazoatrazo.domain.model.colection



data class BoxDefinition(
    val id: String,
    val name: String,
    val emoji: String,
    val description: String,
    val figuresPerOpening: Int = 1,
    val rarityWeights: List<BoxRarityWeight>,
    val coinCost: Int? = null,
    val freeCooldownHours: Int? = null,
)

data class BoxRarityWeight(
    val rarity: Rarity,
    val weight: Int,
)