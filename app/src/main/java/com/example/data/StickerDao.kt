package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StickerDao {
    @Query("SELECT * FROM placed_stickers ORDER BY zOrder ASC")
    fun observePlacedStickers(): Flow<List<PlacedStickerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlacedSticker(sticker: PlacedStickerEntity): Long

    @Update
    suspend fun updatePlacedSticker(sticker: PlacedStickerEntity)

    @Query("DELETE FROM placed_stickers WHERE id = :placedId")
    suspend fun deletePlacedSticker(placedId: Long)

    @Query("DELETE FROM placed_stickers")
    suspend fun clearBoard()
}
