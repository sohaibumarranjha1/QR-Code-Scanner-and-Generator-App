package com.example.qrcodescanner.domain.generator

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.qrcodescanner.domain.model.EyeStyle
import com.example.qrcodescanner.domain.model.FrameStyle
import com.example.qrcodescanner.domain.model.LogoType
import com.example.qrcodescanner.domain.model.PatternStyle
import com.example.qrcodescanner.domain.model.QrDesignConfig
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.util.EnumMap
import kotlin.math.max
import kotlin.math.min

object QrGenerator {

    fun generate(
        content: String,
        config: QrDesignConfig,
        size: Int = 800
    ): Bitmap {
        val hints = EnumMap<EncodeHintType, Any>(EncodeHintType::class.java).apply {
            put(EncodeHintType.CHARACTER_SET, "UTF-8")
            put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H)
            put(EncodeHintType.MARGIN, 2)
        }

        val writer = QRCodeWriter()
        val bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size, hints)
        val matrixWidth = bitMatrix.width
        val matrixHeight = bitMatrix.height

        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(config.bgColor)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = config.fgColor
        }

        val eyePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = config.eyeColor
        }

        val moduleSize = size.toFloat() / matrixWidth

        // Draw Modules
        for (y in 0 until matrixHeight) {
            for (x in 0 until matrixWidth) {
                if (bitMatrix.get(x, y)) {
                    // Check if module is within Eye regions (top-left, top-right, bottom-left 7x7)
                    val isEyeRegion = isEyeRegion(x, y, matrixWidth, matrixHeight)
                    if (isEyeRegion) {
                        // Eye region will be drawn specifically
                        continue
                    }

                    val left = x * moduleSize
                    val top = y * moduleSize
                    val right = left + moduleSize
                    val bottom = top + moduleSize

                    when (config.patternStyle) {
                        PatternStyle.SQUARE -> {
                            canvas.drawRect(left, top, right, bottom, paint)
                        }
                        PatternStyle.DOTS -> {
                            val cx = left + moduleSize / 2f
                            val cy = top + moduleSize / 2f
                            val radius = (moduleSize / 2f) * 0.85f
                            canvas.drawCircle(cx, cy, radius, paint)
                        }
                        PatternStyle.ROUNDED -> {
                            val rect = RectF(left, top, right, bottom)
                            val rx = moduleSize * 0.35f
                            canvas.drawRoundRect(rect, rx, rx, paint)
                        }
                        PatternStyle.SMOOTH -> {
                            val rect = RectF(left, top, right, bottom)
                            canvas.drawRoundRect(rect, moduleSize * 0.5f, moduleSize * 0.5f, paint)
                        }
                    }
                }
            }
        }

        // Draw 3 Finder Pattern Eyes (Top-Left, Top-Right, Bottom-Left)
        drawFinderEye(canvas, 0f, 0f, moduleSize, config.eyeStyle, eyePaint, config.bgColor)
        drawFinderEye(canvas, (matrixWidth - 7) * moduleSize, 0f, moduleSize, config.eyeStyle, eyePaint, config.bgColor)
        drawFinderEye(canvas, 0f, (matrixHeight - 7) * moduleSize, moduleSize, config.eyeStyle, eyePaint, config.bgColor)

        // Draw Center Logo Overlay if enabled
        if (config.logoType != LogoType.NONE && config.logoBitmap != null) {
            val logoSize = (size * 0.22f).toInt()
            val logoLeft = (size - logoSize) / 2
            val logoTop = (size - logoSize) / 2
            val logoRect = RectF(logoLeft.toFloat(), logoTop.toFloat(), (logoLeft + logoSize).toFloat(), (logoTop + logoSize).toFloat())

            // Clear background behind logo
            val clearPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = config.bgColor
                style = Paint.Style.FILL
            }
            val paddedRect = RectF(logoRect).apply { inset(-8f, -8f) }
            canvas.drawRoundRect(paddedRect, 16f, 16f, clearPaint)

            canvas.drawBitmap(config.logoBitmap, null, logoRect, Paint(Paint.FILTER_BITMAP_FLAG))
        }

        // Wrap frame if needed
        return if (config.frameStyle != FrameStyle.NONE) {
            addFrameToBitmap(bitmap, config)
        } else {
            bitmap
        }
    }

    private fun isEyeRegion(x: Int, y: Int, width: Int, height: Int): Boolean {
        val inTopLeft = x in 0..6 && y in 0..6
        val inTopRight = x in (width - 7) until width && y in 0..6
        val inBottomLeft = x in 0..6 && y in (height - 7) until height
        return inTopLeft || inTopRight || inBottomLeft
    }

    private fun drawFinderEye(
        canvas: Canvas,
        startX: Float,
        startY: Float,
        moduleSize: Float,
        style: EyeStyle,
        eyePaint: Paint,
        bgColor: Int
    ) {
        val outerSize = 7 * moduleSize
        val innerMargin = 1 * moduleSize
        val innerSize = 5 * moduleSize
        val centerMargin = 2 * moduleSize
        val centerSize = 3 * moduleSize

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = bgColor
            this.style = Paint.Style.FILL
        }

        val outerRect = RectF(startX, startY, startX + outerSize, startY + outerSize)
        val middleRect = RectF(startX + innerMargin, startY + innerMargin, startX + outerSize - innerMargin, startY + outerSize - innerMargin)
        val innerRect = RectF(startX + centerMargin, startY + centerMargin, startX + outerSize - centerMargin, startY + outerSize - centerMargin)

        when (style) {
            EyeStyle.SQUARE -> {
                canvas.drawRect(outerRect, eyePaint)
                canvas.drawRect(middleRect, bgPaint)
                canvas.drawRect(innerRect, eyePaint)
            }
            EyeStyle.ROUNDED -> {
                val rx = outerSize * 0.25f
                val rxInner = innerSize * 0.2f
                val rxCenter = centerSize * 0.2f
                canvas.drawRoundRect(outerRect, rx, rx, eyePaint)
                canvas.drawRoundRect(middleRect, rxInner, rxInner, bgPaint)
                canvas.drawRoundRect(innerRect, rxCenter, rxCenter, eyePaint)
            }
            EyeStyle.CIRCLE -> {
                canvas.drawOval(outerRect, eyePaint)
                canvas.drawOval(middleRect, bgPaint)
                canvas.drawOval(innerRect, eyePaint)
            }
            EyeStyle.LEAF -> {
                val pathOuter = Path().apply {
                    addRoundRect(outerRect, floatArrayOf(rx(outerSize), rx(outerSize), 0f, 0f, rx(outerSize), rx(outerSize), 0f, 0f), Path.Direction.CW)
                }
                val pathMiddle = Path().apply {
                    addRoundRect(middleRect, floatArrayOf(rx(innerSize), rx(innerSize), 0f, 0f, rx(innerSize), rx(innerSize), 0f, 0f), Path.Direction.CW)
                }
                val pathInner = Path().apply {
                    addRoundRect(innerRect, floatArrayOf(rx(centerSize), rx(centerSize), 0f, 0f, rx(centerSize), rx(centerSize), 0f, 0f), Path.Direction.CW)
                }
                canvas.drawPath(pathOuter, eyePaint)
                canvas.drawPath(pathMiddle, bgPaint)
                canvas.drawPath(pathInner, eyePaint)
            }
        }
    }

    private fun rx(s: Float): Float = s * 0.4f

    private fun addFrameToBitmap(qrBitmap: Bitmap, config: QrDesignConfig): Bitmap {
        val extraPadding = 120
        val framedWidth = qrBitmap.width + 80
        val framedHeight = qrBitmap.height + extraPadding

        val framedBitmap = Bitmap.createBitmap(framedWidth, framedHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(framedBitmap)
        canvas.drawColor(config.bgColor)

        // Draw Outer Frame
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = config.fgColor
            style = Paint.Style.STROKE
            strokeWidth = 10f
        }

        val frameRect = RectF(20f, 20f, framedWidth - 20f, framedHeight - 20f)
        canvas.drawRoundRect(frameRect, 24f, 24f, framePaint)

        // Draw QR bitmap in upper center
        val qrLeft = 40f
        val qrTop = 40f
        canvas.drawBitmap(qrBitmap, qrLeft, qrTop, null)

        // Draw Header/Footer text
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = config.fgColor
            textSize = 36f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }

        val textY = framedHeight - 45f
        canvas.drawText(config.frameText.ifBlank { "SCAN ME" }, framedWidth / 2f, textY, textPaint)

        return framedBitmap
    }

    fun calculateContrastRatio(fgColor: Int, bgColor: Int): Float {
        val l1 = calculateLuminance(fgColor)
        val l2 = calculateLuminance(bgColor)
        val maxL = max(l1, l2)
        val minL = min(l1, l2)
        return (maxL + 0.05f) / (minL + 0.05f)
    }

    private fun calculateLuminance(color: Int): Float {
        val r = Color.red(color) / 255f
        val g = Color.green(color) / 255f
        val b = Color.blue(color) / 255f

        val rs = if (r <= 0.03928f) r / 12.92f else Math.pow(((r + 0.055) / 1.055), 2.4).toFloat()
        val gs = if (g <= 0.03928f) g / 12.92f else Math.pow(((g + 0.055) / 1.055), 2.4).toFloat()
        val bs = if (b <= 0.03928f) b / 12.92f else Math.pow(((b + 0.055) / 1.055), 2.4).toFloat()

        return 0.2126f * rs + 0.7152f * gs + 0.0722f * bs
    }
}
