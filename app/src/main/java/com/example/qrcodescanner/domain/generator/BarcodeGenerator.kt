package com.example.qrcodescanner.domain.generator

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.example.qrcodescanner.domain.model.QrType
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter

object BarcodeGenerator {

    fun generateBarcode(
        content: String,
        type: QrType,
        width: Int = 800,
        height: Int = 320
    ): Bitmap {
        val format = when (type) {
            QrType.BARCODE_EAN13 -> BarcodeFormat.EAN_13
            QrType.BARCODE_EAN8 -> BarcodeFormat.EAN_8
            QrType.BARCODE_UPCA -> BarcodeFormat.UPC_A
            QrType.BARCODE_UPCE -> BarcodeFormat.UPC_E
            QrType.BARCODE_CODE128 -> BarcodeFormat.CODE_128
            QrType.BARCODE_CODE39 -> BarcodeFormat.CODE_39
            QrType.BARCODE_ITF -> BarcodeFormat.ITF
            else -> BarcodeFormat.CODE_128
        }

        val safeContent = sanitizeContent(content, type)

        val writer = MultiFormatWriter()
        val bitMatrix = writer.encode(safeContent, format, width, height)

        val matrixWidth = bitMatrix.width
        val matrixHeight = bitMatrix.height

        val bitmap = Bitmap.createBitmap(matrixWidth, matrixHeight + 60, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        val paint = Paint().apply {
            color = Color.BLACK
        }

        for (x in 0 until matrixWidth) {
            for (y in 0 until matrixHeight) {
                if (bitMatrix.get(x, y)) {
                    canvas.drawPoint(x.toFloat(), y.toFloat(), paint)
                }
            }
        }

        // Draw human readable text below barcode
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 32f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }

        canvas.drawText(safeContent, matrixWidth / 2f, matrixHeight + 45f, textPaint)

        return bitmap
    }

    private fun sanitizeContent(content: String, type: QrType): String {
        return when (type) {
            QrType.BARCODE_EAN13 -> content.filter { it.isDigit() }.padEnd(13, '0').take(13)
            QrType.BARCODE_EAN8 -> content.filter { it.isDigit() }.padEnd(8, '0').take(8)
            QrType.BARCODE_UPCA -> content.filter { it.isDigit() }.padEnd(12, '0').take(12)
            QrType.BARCODE_UPCE -> content.filter { it.isDigit() }.padEnd(8, '0').take(8)
            else -> content.ifBlank { "1234567890" }
        }
    }
}
