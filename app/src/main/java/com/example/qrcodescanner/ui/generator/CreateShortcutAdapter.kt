package com.example.qrcodescanner.ui.generator

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.qrcodescanner.databinding.ItemCreateShortcutBinding
import com.example.qrcodescanner.domain.model.QrType
import com.example.qrcodescanner.ui.home.ShortcutAdapter

class CreateShortcutAdapter(
    private var items: List<QrType>,
    private val onClick: (QrType) -> Unit
) : RecyclerView.Adapter<CreateShortcutAdapter.ViewHolder>() {

    fun updateData(newItems: List<QrType>) {
        items = newItems
        notifyDataSetChanged()
    }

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
            binding.ivShortcutIcon.setImageResource(ShortcutAdapter.getIconForType(type))

            binding.root.setOnClickListener { onClick(type) }
        }
    }
}
