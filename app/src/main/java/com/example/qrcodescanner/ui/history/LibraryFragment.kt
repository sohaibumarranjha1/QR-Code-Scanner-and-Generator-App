package com.example.qrcodescanner.ui.history

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.PopupMenu
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.qrcodescanner.R
import com.example.qrcodescanner.databinding.DialogQrDetailBinding
import com.example.qrcodescanner.databinding.FragmentLibraryBinding
import com.example.qrcodescanner.domain.export.ExportFormat
import com.example.qrcodescanner.domain.export.Exporter
import com.example.qrcodescanner.domain.generator.QrGenerator
import com.example.qrcodescanner.domain.model.QrDesignConfig
import com.example.qrcodescanner.domain.model.QrItem
import com.example.qrcodescanner.domain.model.QrType
import com.example.qrcodescanner.ui.home.QrHistoryAdapter
import com.example.qrcodescanner.ui.main.MainViewModel
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.launch

class LibraryFragment : Fragment() {

    private var _binding: FragmentLibraryBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels()
    private lateinit var historyAdapter: QrHistoryAdapter

    private var currentTab = TabMode.ALL
    private var sortMode = SortMode.NEWEST
    private var typeFilter: QrType? = null
    private var searchQuery = ""
    private var rawItemsList = emptyList<QrItem>()

    enum class TabMode {
        ALL, SCANNED, CREATED, FAVORITES
    }

    enum class SortMode {
        NEWEST, OLDEST, NAME_AZ
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLibraryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        historyAdapter = QrHistoryAdapter(emptyList(),
            onItemClick = { item -> showDetailSheet(item) },
            onFavoriteClick = { item -> viewModel.toggleFavorite(item) }
        )

        binding.rvLibraryItems.layoutManager = LinearLayoutManager(requireContext())
        binding.rvLibraryItems.adapter = historyAdapter

        binding.btnLibraryFilter.setOnClickListener {
            showFilterMenu()
        }

        setupTabs()
        setupSearch()
        observeData()
    }

    private fun showFilterMenu() {
        val bottomSheet = BottomSheetDialog(requireContext())
        val dialogView = layoutInflater.inflate(R.layout.dialog_history_filter, null)
        bottomSheet.setContentView(dialogView)

        val sortNewest = dialogView.findViewById<View>(R.id.sort_newest)
        val sortOldest = dialogView.findViewById<View>(R.id.sort_oldest)
        val sortName = dialogView.findViewById<View>(R.id.sort_name)

        val radioNewest = dialogView.findViewById<android.widget.RadioButton>(R.id.radio_sort_newest)
        val radioOldest = dialogView.findViewById<android.widget.RadioButton>(R.id.radio_sort_oldest)
        val radioName = dialogView.findViewById<android.widget.RadioButton>(R.id.radio_sort_name)

        fun updateSortUI(selected: SortMode) {
            radioNewest.isChecked = selected == SortMode.NEWEST
            radioOldest.isChecked = selected == SortMode.OLDEST
            radioName.isChecked = selected == SortMode.NAME_AZ

            sortNewest.setBackgroundResource(if (selected == SortMode.NEWEST) R.drawable.bg_card_gold_border else R.drawable.bg_card_dark)
            sortOldest.setBackgroundResource(if (selected == SortMode.OLDEST) R.drawable.bg_card_gold_border else R.drawable.bg_card_dark)
            sortName.setBackgroundResource(if (selected == SortMode.NAME_AZ) R.drawable.bg_card_gold_border else R.drawable.bg_card_dark)
        }

        updateSortUI(sortMode)

        sortNewest.setOnClickListener {
            sortMode = SortMode.NEWEST
            updateSortUI(sortMode)
            applyFilters()
            bottomSheet.dismiss()
        }

        sortOldest.setOnClickListener {
            sortMode = SortMode.OLDEST
            updateSortUI(sortMode)
            applyFilters()
            bottomSheet.dismiss()
        }

        sortName.setOnClickListener {
            sortMode = SortMode.NAME_AZ
            updateSortUI(sortMode)
            applyFilters()
            bottomSheet.dismiss()
        }

        val typeChips = mapOf(
            dialogView.findViewById<android.widget.TextView>(R.id.filter_all) to null,
            dialogView.findViewById<android.widget.TextView>(R.id.filter_website) to QrType.WEBSITE,
            dialogView.findViewById<android.widget.TextView>(R.id.filter_whatsapp) to QrType.WHATSAPP,
            dialogView.findViewById<android.widget.TextView>(R.id.filter_contact) to QrType.CONTACT,
            dialogView.findViewById<android.widget.TextView>(R.id.filter_payment) to QrType.PAYMENT,
            dialogView.findViewById<android.widget.TextView>(R.id.filter_wifi) to QrType.WIFI,
            dialogView.findViewById<android.widget.TextView>(R.id.filter_location) to QrType.LOCATION,
            dialogView.findViewById<android.widget.TextView>(R.id.filter_barcode) to QrType.BARCODE_EAN13
        )

        typeChips.forEach { (chipView, type) ->
            val isSelected = typeFilter == type
            chipView?.setBackgroundResource(if (isSelected) R.drawable.bg_chip_selected else R.drawable.bg_chip_unselected)
            chipView?.setTextColor(requireContext().getColor(if (isSelected) R.color.text_on_gold else R.color.text_secondary))

            chipView?.setOnClickListener {
                typeFilter = type
                applyFilters()
                bottomSheet.dismiss()
            }
        }

        bottomSheet.show()
    }

    private fun setupTabs() {
        val tabs = mapOf(
            binding.tabLibAll to TabMode.ALL,
            binding.tabLibScanned to TabMode.SCANNED,
            binding.tabLibCreated to TabMode.CREATED,
            binding.tabLibFavorites to TabMode.FAVORITES
        )

        tabs.forEach { (tabView, mode) ->
            tabView.setOnClickListener {
                currentTab = mode
                tabs.keys.forEach { t ->
                    t.setBackgroundResource(R.drawable.bg_chip_unselected)
                    t.setTextColor(requireContext().getColor(R.color.text_secondary))
                }
                tabView.setBackgroundResource(R.drawable.bg_chip_selected)
                tabView.setTextColor(requireContext().getColor(R.color.text_on_gold))

                applyFilters()
            }
        }
    }

    private fun setupSearch() {
        binding.etLibrarySearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString()?.lowercase().orEmpty()
                applyFilters()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.allItems.collect { list ->
                    rawItemsList = list
                    applyFilters()
                }
            }
        }
    }

    private fun applyFilters() {
        var filtered = when (currentTab) {
            TabMode.ALL -> rawItemsList
            TabMode.SCANNED -> rawItemsList.filter { !it.isCreated }
            TabMode.CREATED -> rawItemsList.filter { it.isCreated }
            TabMode.FAVORITES -> rawItemsList.filter { it.isFavorite }
        }

        if (typeFilter != null) {
            filtered = if (typeFilter == QrType.BARCODE_EAN13) {
                filtered.filter { it.type.isBarcode }
            } else {
                filtered.filter { it.type == typeFilter }
            }
        }

        if (searchQuery.isNotBlank()) {
            filtered = filtered.filter {
                it.title.lowercase().contains(searchQuery) || it.content.lowercase().contains(searchQuery)
            }
        }

        filtered = when (sortMode) {
            SortMode.NEWEST -> filtered.sortedByDescending { it.timestamp }
            SortMode.OLDEST -> filtered.sortedBy { it.timestamp }
            SortMode.NAME_AZ -> filtered.sortedBy { it.title.lowercase() }
        }

        historyAdapter.updateData(filtered)
        binding.tvEmptyHistory.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun showDetailSheet(item: QrItem) {
        val dialog = BottomSheetDialog(requireContext())
        val dialogBinding = DialogQrDetailBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)

        dialogBinding.tvDetailTitle.text = item.title.ifBlank { item.type.title }
        dialogBinding.tvDetailContent.text = item.content

        val qrBitmap = QrGenerator.generate(
            content = item.content,
            config = item.designConfig ?: QrDesignConfig(),
            size = 400
        )
        dialogBinding.ivDetailQr.setImageBitmap(qrBitmap)

        dialogBinding.btnDetailOpen.setOnClickListener {
            com.example.qrcodescanner.domain.util.ActionUtils.openPayload(requireContext(), item.content)
            dialog.dismiss()
        }

        dialogBinding.btnDetailCopy.setOnClickListener {
            val clipboard = requireContext().getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
            val clip = android.content.ClipData.newPlainText("Payload", item.content)
            clipboard.setPrimaryClip(clip)
            com.example.qrcodescanner.domain.util.ToastUtils.showToast(requireContext(), "Copied to clipboard", R.drawable.ic_copy)
            dialog.dismiss()
        }

        dialogBinding.btnDetailShare.setOnClickListener {
            dialog.dismiss()
            val uri = Exporter.exportBitmap(requireContext(), qrBitmap, ExportFormat.PNG)
            uri?.let {
                val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(android.content.Intent.EXTRA_STREAM, uri)
                    addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startActivity(android.content.Intent.createChooser(intent, "Share QR Code"))
            }
        }

        dialogBinding.btnDetailDelete.setOnClickListener {
            viewModel.deleteItem(item)
            dialog.dismiss()
        }

        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
