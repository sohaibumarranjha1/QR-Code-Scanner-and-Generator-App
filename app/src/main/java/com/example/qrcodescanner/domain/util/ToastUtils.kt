package com.example.qrcodescanner.domain.util

import android.content.Context
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import com.example.qrcodescanner.R

object ToastUtils {
    fun showToast(context: Context, message: String, iconRes: Int = R.drawable.ic_check) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            try {
                val inflater = LayoutInflater.from(context)
                val layout: View = inflater.inflate(R.layout.layout_custom_toast, null)
                val iconView = layout.findViewById<ImageView>(R.id.iv_toast_icon)
                val textView = layout.findViewById<TextView>(R.id.tv_toast_message)

                iconView.setImageResource(iconRes)
                textView.text = message

                @Suppress("DEPRECATION")
                val toast = Toast(context.applicationContext).apply {
                    duration = Toast.LENGTH_SHORT
                    view = layout
                }
                toast.show()
                return
            } catch (_: Exception) {
            }
        }
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}
