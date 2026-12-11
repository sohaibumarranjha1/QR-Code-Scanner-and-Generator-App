package com.example.qrcodescanner.domain.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object ActionUtils {
    fun openPayload(context: Context, payload: String) {
        val parsed = runCatching { Uri.parse(payload) }.getOrNull()
        val scheme = parsed?.scheme?.lowercase()
        val intent = when {
            scheme in setOf("http", "https") && !parsed?.host.isNullOrBlank() -> {
                Intent(Intent.ACTION_VIEW, parsed)
            }
            scheme == "tel" || (payload.all { it.isDigit() || it == '+' || it == '-' || it == ' ' } && payload.length >= 3) -> {
                val phoneNum = if (scheme == "tel") payload else "tel:$payload"
                Intent(Intent.ACTION_VIEW, Uri.parse(phoneNum))
            }
            scheme == "mailto" || scheme == "geo" || scheme == "sms" -> {
                Intent(Intent.ACTION_VIEW, parsed)
            }
            else -> {
                if (payload.contains(".") && !payload.contains(" ")) {
                    val url = if (!payload.startsWith("http://") && !payload.startsWith("https://")) "https://$payload" else payload
                    Intent(Intent.ACTION_VIEW, Uri.parse(url))
                } else {
                    null
                }
            }
        }

        if (intent != null) {
            runCatching { context.startActivity(intent) }
                .onFailure { Toast.makeText(context, "No application found to open this action", Toast.LENGTH_SHORT).show() }
        } else {
            Toast.makeText(context, "This content cannot be opened directly. Copy or share it instead.", Toast.LENGTH_LONG).show()
        }
    }
}
