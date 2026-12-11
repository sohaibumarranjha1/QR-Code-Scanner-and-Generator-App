package com.example.qrcodescanner.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.qrcodescanner.R
import com.example.qrcodescanner.databinding.ItemCreateShortcutBinding
import com.example.qrcodescanner.domain.model.QrType

class ShortcutAdapter(
    private val items: List<QrType>,
    private val onClick: (QrType) -> Unit
) : RecyclerView.Adapter<ShortcutAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCreateShortcutBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class ViewHolder(private val binding: ItemCreateShortcutBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(type: QrType) {
            binding.tvShortcutTitle.text = type.title
            binding.ivShortcutIcon.setImageResource(getIconForType(type))

            binding.root.setOnClickListener { onClick(type) }
        }
    }

    companion object {
        fun getIconForType(type: QrType): Int {
            return when (type) {
                QrType.WEBSITE -> R.drawable.ic_type_generic
                QrType.WIFI -> R.drawable.ic_type_generic
                QrType.CONTACT -> R.drawable.ic_type_generic
                QrType.WHATSAPP -> R.drawable.ic_type_generic
                QrType.LOCATION -> R.drawable.ic_type_generic
                QrType.EMAIL -> R.drawable.ic_type_generic
                QrType.INSTAGRAM -> R.drawable.ic_type_generic
                QrType.FACEBOOK -> R.drawable.ic_type_generic
                QrType.LINKEDIN -> R.drawable.ic_type_generic
                QrType.TIKTOK -> R.drawable.ic_type_generic
                QrType.YOUTUBE -> R.drawable.ic_type_generic
                QrType.BARCODE_EAN13 -> R.drawable.ic_nav_scan
                else -> R.drawable.ic_type_generic
            }
        }
    }
}
