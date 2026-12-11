package com.example.qrcodescanner.data.local.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface QrItemDao {
    @Query("SELECT * FROM qr_items ORDER BY timestamp DESC")
    fun getAllItems(): Flow<List<QrItemEntity>>

    @Query("SELECT * FROM qr_items WHERE isCreated = 0 ORDER BY timestamp DESC")
    fun getScannedItems(): Flow<List<QrItemEntity>>

    @Query("SELECT * FROM qr_items WHERE isCreated = 1 ORDER BY timestamp DESC")
    fun getCreatedItems(): Flow<List<QrItemEntity>>

    @Query("SELECT * FROM qr_items WHERE isFavorite = 1 ORDER BY timestamp DESC")
    fun getFavoriteItems(): Flow<List<QrItemEntity>>

    @Query("SELECT * FROM qr_items WHERE id = :id")
    suspend fun getItemById(id: Long): QrItemEntity?

    @Query("SELECT COUNT(*) FROM qr_items WHERE isCreated = 0")
    fun getScannedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM qr_items WHERE isCreated = 1")
    fun getCreatedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM qr_items")
    fun getTotalCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: QrItemEntity): Long

    @Update
    suspend fun updateItem(item: QrItemEntity)

    @Delete
    suspend fun deleteItem(item: QrItemEntity)

    @Query("DELETE FROM qr_items")
    suspend fun clearAll(): Int
}
