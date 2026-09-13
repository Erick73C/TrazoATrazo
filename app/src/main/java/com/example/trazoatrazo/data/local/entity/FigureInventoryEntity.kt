package com.example.trazoatrazo.data.local.entity

import androidx.room.Entity

@Entity(tableName = "figure_inventory", primaryKeys = ["figureId", "variantId"])
data class FigureInventoryEntity(
    val figureId: String,
    val variantId: String = "base",
    val starLevel: Int,
    val timesObtained: Int,
    val firstObtainedAt: Long,
    val lastObtainedAt: Long,
    val isFavorite: Boolean = false
)
