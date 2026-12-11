package com.example.qrcodescanner.domain.model

enum class QrCategory(val displayName: String) {
    LINKS("Links"),
    PEOPLE("People"),
    CONNECT("Connect"),
    PAY("Pay"),
    SOCIAL("Social"),
    BARCODES("Barcodes"),
    BULK("Bulk")
}

enum class QrType(
    val title: String,
    val category: QrCategory,
    val isBarcode: Boolean = false
) {
    WEBSITE("Website URL", QrCategory.LINKS),
    WIFI("Wi-Fi Network", QrCategory.CONNECT),
    CONTACT("Contact vCard", QrCategory.PEOPLE),
    WHATSAPP("WhatsApp", QrCategory.CONNECT),
    LOCATION("Location Map", QrCategory.CONNECT),
    EMAIL("Email Address", QrCategory.PEOPLE),
    TEXT("Plain Text", QrCategory.LINKS),
    EVENT("Calendar Event", QrCategory.PEOPLE),
    PAYMENT("Payment", QrCategory.PAY),

    // Social Media
    INSTAGRAM("Instagram", QrCategory.SOCIAL),
    FACEBOOK("Facebook", QrCategory.SOCIAL),
    LINKEDIN("LinkedIn", QrCategory.SOCIAL),
    TIKTOK("TikTok", QrCategory.SOCIAL),
    YOUTUBE("YouTube", QrCategory.SOCIAL),
    X("X (Twitter)", QrCategory.SOCIAL),
    TELEGRAM("Telegram", QrCategory.SOCIAL),
    SNAPCHAT("Snapchat", QrCategory.SOCIAL),
    PINTEREST("Pinterest", QrCategory.SOCIAL),
    REDDIT("Reddit", QrCategory.SOCIAL),
    TWITCH("Twitch", QrCategory.SOCIAL),
    SPOTIFY("Spotify", QrCategory.SOCIAL),
    DISCORD("Discord", QrCategory.SOCIAL),
    GITHUB("GitHub", QrCategory.SOCIAL),
    THREADS("Threads", QrCategory.SOCIAL),

    // Barcodes with user-friendly descriptions
    BARCODE_EAN13("Retail Product Barcode (EAN-13)", QrCategory.BARCODES, true),
    BARCODE_EAN8("Compact Retail Barcode (EAN-8)", QrCategory.BARCODES, true),
    BARCODE_UPCA("Supermarket Item (UPC-A)", QrCategory.BARCODES, true),
    BARCODE_UPCE("Small Retail Item (UPC-E)", QrCategory.BARCODES, true),
    BARCODE_CODE128("Logistics & Inventory Label (Code 128)", QrCategory.BARCODES, true),
    BARCODE_CODE39("Industrial & Shipping Label (Code 39)", QrCategory.BARCODES, true),
    BARCODE_ITF("Interleaved Packaging Barcode (ITF)", QrCategory.BARCODES, true),

    BULK_CSV("Bulk CSV", QrCategory.BULK)
}
