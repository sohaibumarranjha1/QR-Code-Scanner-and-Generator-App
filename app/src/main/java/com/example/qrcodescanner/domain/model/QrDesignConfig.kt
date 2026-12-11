package com.example.qrcodescanner.domain.model

import android.graphics.Bitmap
import android.graphics.Color

enum class PatternStyle {
    SQUARE, DOTS, ROUNDED, SMOOTH
}

enum class EyeStyle {
    SQUARE, ROUNDED, CIRCLE, LEAF
}

enum class LogoType {
    NONE, APERTURE, CUSTOM
}

enum class FrameStyle {
    NONE, SIMPLE, BADGE, HEADER_FOOTER
}

data class QrDesignConfig(
    val fgColor: Int = Color.parseColor("#0D0D0B"),
    val bgColor: Int = Color.parseColor("#FFFFFF"),
    val eyeColor: Int = Color.parseColor("#0D0D0B"),
    val patternStyle: PatternStyle = PatternStyle.SQUARE,
    val eyeStyle: EyeStyle = EyeStyle.SQUARE,
    val logoType: LogoType = LogoType.NONE,
    val logoBitmap: Bitmap? = null,
    val frameStyle: FrameStyle = FrameStyle.NONE,
    val frameText: String = "SCAN ME",
    val contrastRatio: Float = 14.2f,
    val isScanSafe: Boolean = true
)
