package com.example.qrcodescanner.data.repository

import com.example.qrcodescanner.data.local.db.AppDatabase
import com.example.qrcodescanner.data.local.db.FolderEntity
import com.example.qrcodescanner.data.local.db.QrItemEntity
import com.example.qrcodescanner.data.local.preferences.UserPreferencesRepository
import com.example.qrcodescanner.domain.model.QrItem
import com.example.qrcodescanner.domain.model.QrType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class QrRepository(
    private val database: AppDatabase,
    val userPreferences: UserPreferencesRepository
) {
    private val qrItemDao = database.qrItemDao()
    private val folderDao = database.folderDao()

    val allItems: Flow<List<QrItem>> = qrItemDao.getAllItems().map { list -> list.map { it.toDomain() } }
    val scannedItems: Flow<List<QrItem>> = qrItemDao.getScannedItems().map { list -> list.map { it.toDomain() } }
    val createdItems: Flow<List<QrItem>> = qrItemDao.getCreatedItems().map { list -> list.map { it.toDomain() } }
    val favoriteItems: Flow<List<QrItem>> = qrItemDao.getFavoriteItems().map { list -> list.map { it.toDomain() } }

    val scannedCount: Flow<Int> = qrItemDao.getScannedCount()
    val createdCount: Flow<Int> = qrItemDao.getCreatedCount()
    val totalCount: Flow<Int> = qrItemDao.getTotalCount()

    val folders: Flow<List<FolderEntity>> = folderDao.getAllFolders()

    suspend fun saveItem(item: QrItem): Long {
        return qrItemDao.insertItem(QrItemEntity.fromDomain(item))
    }

    suspend fun updateItem(item: QrItem) {
        qrItemDao.updateItem(QrItemEntity.fromDomain(item))
    }

    suspend fun deleteItem(item: QrItem) {
        qrItemDao.deleteItem(QrItemEntity.fromDomain(item))
    }

    suspend fun getItemById(id: Long): QrItem? {
        return qrItemDao.getItemById(id)?.toDomain()
    }

    suspend fun clearAllHistory() {
        qrItemDao.clearAll()
    }

    suspend fun populateInitialDataIfEmpty() {
        // Pre-populate mock initial items for a rich first-run experience if empty
    }
}
