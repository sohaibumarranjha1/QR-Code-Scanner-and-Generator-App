package com.example.qrcodescanner.ui.language

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.qrcodescanner.databinding.ItemLanguageBinding

data class LanguageItem(
    val code: String,
    val name: String,
    val nativeName: String,
    val flagEmoji: String,
    val isRtl: Boolean = false
)

class LanguageAdapter(
    private var items: List<LanguageItem>,
    private var selectedCode: String,
    private val onSelect: (LanguageItem) -> Unit
) : RecyclerView.Adapter<LanguageAdapter.ViewHolder>() {

    fun updateData(newItems: List<LanguageItem>, newSelected: String) {
        items = newItems
        selectedCode = newSelected
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemLanguageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class ViewHolder(private val binding: ItemLanguageBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: LanguageItem) {
            binding.tvLanguageFlag.text = item.flagEmoji
            binding.tvLanguageName.text = item.name
            binding.tvLanguageNative.text = item.nativeName

            val isSelected = item.code == selectedCode
            binding.ivLanguageCheck.visibility = if (isSelected) View.VISIBLE else View.GONE

            binding.root.setOnClickListener {
                selectedCode = item.code
                notifyDataSetChanged()
                onSelect(item)
            }
        }
    }
}
