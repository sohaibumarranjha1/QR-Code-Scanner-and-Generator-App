package com.example.qrcodescanner.domain.model

data class QrItem(
    val id: Long = 0,
    val title: String,
    val content: String,
    val type: QrType,
    val isCreated: Boolean,
    val isFavorite: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
    val folderId: Long? = null,
    val designConfig: QrDesignConfig? = null
)
