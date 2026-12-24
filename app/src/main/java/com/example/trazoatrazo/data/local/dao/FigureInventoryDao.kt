package com.example.trazoatrazo.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.trazoatrazo.data.local.entity.FigureInventoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FigureInventoryDao {
    @Upsert
    suspend fun upsert(entity: FigureInventoryEntity)

    @Query("SELECT * FROM figure_inventory WHERE figureId = :figureId AND variantId = :variantId")
    suspend fun getByKey(figureId: String, variantId: String): FigureInventoryEntity?

    @Query("SELECT * FROM figure_inventory")
    fun observeAll(): Flow<List<FigureInventoryEntity>>

    @Query("SELECT * FROM figure_inventory")
    suspend fun getAll(): List<FigureInventoryEntity>
}