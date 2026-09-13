package com.example.trazoatrazo.domain.model.colection

import androidx.compose.runtime.Immutable

@Immutable
data class CollectionDefinition(
    val id: String,
    val title: String,
    val emoji: String,
    val franchise: String,
    val figureIds: List<String>,            // orden de aparición en la estantería
    val isTemporary: Boolean = false,       // reservado v6.0
    val seasonYear: Int? = null,            // reservado v6.0
    val completionRewardId: String? = null  // reservado v5.6 (tema/fuente/partícula exclusiva)
)