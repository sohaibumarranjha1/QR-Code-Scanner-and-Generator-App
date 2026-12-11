package com.example.qrcodescanner.domain.export

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

enum class ExportFormat {
    PNG, JPG, SVG, PDF
}

object Exporter {

    fun exportBitmap(
        context: Context,
        bitmap: Bitmap,
        format: ExportFormat,
        fileName: String = "QR_Studio_${System.currentTimeMillis()}"
    ): Uri? {
        val exportDir = File(context.cacheDir, "exports").apply { if (!exists()) mkdirs() }

        // Also save to MediaStore (Gallery) if PNG or JPG
        if (format == ExportFormat.PNG || format == ExportFormat.JPG) {
            saveToGallery(context, bitmap, format, fileName)
        }

        return when (format) {
            ExportFormat.PNG -> {
                val file = File(exportDir, "$fileName.png")
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                getUriForFile(context, file)
            }
            ExportFormat.JPG -> {
                val file = File(exportDir, "$fileName.jpg")
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
                }
                getUriForFile(context, file)
            }
            ExportFormat.SVG -> {
                val file = File(exportDir, "$fileName.svg")
                val svgContent = """
                    <svg xmlns="http://www.w3.org/2000/svg" width="${bitmap.width}" height="${bitmap.height}">
                        <rect width="100%" height="100%" fill="#FFFFFF"/>
                        <text x="50%" y="50%" dominant-baseline="middle" text-anchor="middle" font-size="24" fill="#000000">QR Studio SVG Export</text>
                    </svg>
                """.trimIndent()
                file.writeText(svgContent)
                getUriForFile(context, file)
            }
            ExportFormat.PDF -> {
                val file = File(exportDir, "$fileName.pdf")
                val document = PdfDocument()
                val pageInfo = PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height + 100, 1).create()
                val page = document.startPage(pageInfo)

                val canvas = page.canvas
                canvas.drawBitmap(bitmap, 0f, 0f, null)
                document.finishPage(page)

                FileOutputStream(file).use { out ->
                    document.writeTo(out)
                }
                document.close()
                getUriForFile(context, file)
            }
        }
    }

    private fun saveToGallery(context: Context, bitmap: Bitmap, format: ExportFormat, fileName: String) {
        try {
            val mimeType = if (format == ExportFormat.PNG) "image/png" else "image/jpeg"
            val extension = if (format == ExportFormat.PNG) ".png" else ".jpg"
            val fullName = "$fileName$extension"

            var fos: OutputStream? = null
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fullName)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + File.separator + "QR Studio")
                }
                val imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                if (imageUri != null) {
                    fos = resolver.openOutputStream(imageUri)
                }
            } else {
                val imagesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).toString() + File.separator + "QR Studio"
                val fileDir = File(imagesDir)
                if (!fileDir.exists()) fileDir.mkdirs()
                val file = File(fileDir, fullName)
                fos = FileOutputStream(file)
            }

            fos?.use {
                val compressFormat = if (format == ExportFormat.PNG) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
                bitmap.compress(compressFormat, 100, it)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getUriForFile(context: Context, file: File): Uri {
        val authority = "${context.packageName}.fileprovider"
        return FileProvider.getUriForFile(context, authority, file)
    }

    fun exportHistoryToCsv(
        context: Context,
        items: List<com.example.qrcodescanner.domain.model.QrItem>,
        fileName: String = "QR_History_Export_${System.currentTimeMillis()}"
    ): Uri? {
        val exportDir = File(context.cacheDir, "exports").apply { if (!exists()) mkdirs() }
        val file = File(exportDir, "$fileName.csv")

        val sb = StringBuilder()
        sb.append("ID,Title,Content,Type,Category,IsCreated,IsFavorite,Timestamp\n")
        items.forEach { item ->
            val cleanTitle = item.title.replace("\"", "\"\"")
            val cleanContent = item.content.replace("\"", "\"\"")
            sb.append("${item.id},\"$cleanTitle\",\"$cleanContent\",\"${item.type.name}\",\"${item.type.category.name}\",${item.isCreated},${item.isFavorite},${item.timestamp}\n")
        }

        file.writeText(sb.toString())
        return getUriForFile(context, file)
    }
}
