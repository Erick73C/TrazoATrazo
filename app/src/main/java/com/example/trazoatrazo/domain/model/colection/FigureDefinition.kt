package com.example.trazoatrazo.domain.model.colection

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable

@Immutable
data class FigureDefinition(
    val id: String,                        // estable, ej. "girasol_figure"
    val collectionNumber: Int,             // "#045" dentro de su colección
    val name: String,
    val collectionId: String,              // a qué CollectionDefinition pertenece
    val franchise: String,                 // "Trazo a Trazo", "Marvel"...
    val rarity: Rarity,
    val availableVariantIds: List<String> = emptyList(), // vacío = solo BASE por ahora
    val linkedDrawingId: String? = null,    // Routes.Drawings.* — reutiliza el Canvas ya existente
    val seasonYear: Int? = null,            // null ahora; se usa en v6.0 (fantasma_2026 vs 2027)
    @get:DrawableRes val imageRes: Int? = null, // ID de recurso de imagen (ej. R.drawable.foto)
    val iconEmoji: String? = null,          // Emoji característico de la figura (ej. "🌻", "🐢", "🦇")
)


