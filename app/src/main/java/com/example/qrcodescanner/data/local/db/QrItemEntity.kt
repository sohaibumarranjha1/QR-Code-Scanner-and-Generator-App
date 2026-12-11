package com.example.qrcodescanner.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.qrcodescanner.domain.model.QrItem
import com.example.qrcodescanner.domain.model.QrType

@Entity(tableName = "qr_items")
data class QrItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val content: String,
    val type: String,
    val isCreated: Boolean,
    val isFavorite: Boolean,
    val timestamp: Long,
    val folderId: Long?,
    val fgColor: Int?,
    val bgColor: Int?,
    val patternStyle: String?,
    val eyeStyle: String?,
    val logoType: String?,
    val frameStyle: String?,
    val frameText: String?
) {
    fun toDomain(): QrItem {
        val qrType = runCatching { QrType.valueOf(type) }.getOrDefault(QrType.WEBSITE)
        return QrItem(
            id = id,
            title = title,
            content = content,
            type = qrType,
            isCreated = isCreated,
            isFavorite = isFavorite,
            timestamp = timestamp,
            folderId = folderId
        )
    }

    companion object {
        fun fromDomain(item: QrItem): QrItemEntity {
            return QrItemEntity(
                id = item.id,
                title = item.title,
                content = item.content,
                type = item.type.name,
                isCreated = item.isCreated,
                isFavorite = item.isFavorite,
                timestamp = item.timestamp,
                folderId = item.folderId,
                fgColor = item.designConfig?.fgColor,
                bgColor = item.designConfig?.bgColor,
                patternStyle = item.designConfig?.patternStyle?.name,
                eyeStyle = item.designConfig?.eyeStyle?.name,
                logoType = item.designConfig?.logoType?.name,
                frameStyle = item.designConfig?.frameStyle?.name,
                frameText = item.designConfig?.frameText
            )
        }
    }
}
