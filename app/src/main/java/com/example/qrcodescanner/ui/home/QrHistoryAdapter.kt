package com.example.qrcodescanner.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.qrcodescanner.R
import com.example.qrcodescanner.databinding.ItemQrHistoryBinding
import com.example.qrcodescanner.domain.model.QrItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class QrHistoryAdapter(
    private var items: List<QrItem>,
    private val onItemClick: (QrItem) -> Unit,
    private val onFavoriteClick: (QrItem) -> Unit
) : RecyclerView.Adapter<QrHistoryAdapter.ViewHolder>() {

    fun updateData(newItems: List<QrItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemQrHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class ViewHolder(private val binding: ItemQrHistoryBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: QrItem) {
            binding.tvItemTitle.text = item.title.ifBlank { item.content }

            val actionText = if (item.isCreated) "Created" else "Scanned"
            val timeStr = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date(item.timestamp))
            binding.tvItemSubtitle.text = "${item.type.title} · $actionText $timeStr"

            binding.ivItemIcon.setImageResource(ShortcutAdapter.getIconForType(item.type))

            if (item.isFavorite) {
                binding.btnItemFavorite.setImageResource(R.drawable.ic_star_filled)
                binding.btnItemFavorite.setColorFilter(binding.root.context.getColor(R.color.gold_primary))
            } else {
                binding.btnItemFavorite.setImageResource(R.drawable.ic_star)
                binding.btnItemFavorite.setColorFilter(binding.root.context.getColor(R.color.text_muted))
            }

            binding.root.setOnClickListener { onItemClick(item) }
            binding.btnItemFavorite.setOnClickListener { onFavoriteClick(item) }
        }
    }
}
