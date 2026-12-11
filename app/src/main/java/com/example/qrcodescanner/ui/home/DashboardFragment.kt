package com.example.qrcodescanner.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.qrcodescanner.R
import com.example.qrcodescanner.databinding.FragmentDashboardBinding
import com.example.qrcodescanner.domain.model.QrType
import com.example.qrcodescanner.ui.generator.CreateFragment
import com.example.qrcodescanner.ui.main.MainViewModel
import com.example.qrcodescanner.ui.paywall.PaywallFragment
import com.example.qrcodescanner.ui.scanner.ScannerFragment
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.launch

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels()
    private lateinit var shortcutAdapter: ShortcutAdapter
    private lateinit var recentAdapter: QrHistoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupShortcutsGrid()
        setupRecentList()
        observeData()

        binding.ivProHeader.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, PaywallFragment())
                .addToBackStack(null)
                .commit()
        }

        binding.btnQuickScanStart.setOnClickListener {
            (activity as? com.example.qrcodescanner.MainActivity)?.updateNavSelection(2)
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, ScannerFragment())
                .addToBackStack(null)
                .commit()
        }

        binding.btnViewAllCreate.setOnClickListener {
            (activity as? com.example.qrcodescanner.MainActivity)?.updateNavSelection(1)
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, CreateFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    private fun setupShortcutsGrid() {
        val shortcuts = listOf(
            QrType.WEBSITE,
            QrType.WIFI,
            QrType.CONTACT,
            QrType.WHATSAPP
        )
        shortcutAdapter = ShortcutAdapter(shortcuts) { selectedType ->
            viewModel.setCreateSetup(selectedType, "")
            (activity as? com.example.qrcodescanner.MainActivity)?.updateNavSelection(1)
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, CreateFragment())
                .addToBackStack(null)
                .commit()
        }
        binding.rvCreateShortcuts.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvCreateShortcuts.adapter = shortcutAdapter
    }

    private fun setupRecentList() {
        recentAdapter = QrHistoryAdapter(emptyList(),
            onItemClick = { item -> showDetailSheet(item) },
            onFavoriteClick = { item -> viewModel.toggleFavorite(item) }
        )
        binding.rvRecentItems.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRecentItems.adapter = recentAdapter
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.scannedCount.collect { count ->
                        binding.tvCounterScannedVal.text = count.toString()
                    }
                }
                launch {
                    viewModel.createdCount.collect { count ->
                        binding.tvCounterCreatedVal.text = count.toString()
                    }
                }
                launch {
                    viewModel.allItems.collect { list ->
                        recentAdapter.updateData(list.take(5))
                    }
                }
            }
        }
    }

    private fun showDetailSheet(item: com.example.qrcodescanner.domain.model.QrItem) {
        val dialog = BottomSheetDialog(requireContext())
        val dialogBinding = com.example.qrcodescanner.databinding.DialogQrDetailBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)

        dialogBinding.tvDetailTitle.text = item.title.ifBlank { item.type.title }
        dialogBinding.tvDetailContent.text = item.content

        // Render preview in dialog
        val qrBitmap = com.example.qrcodescanner.domain.generator.QrGenerator.generate(
            content = item.content,
            config = item.designConfig ?: com.example.qrcodescanner.domain.model.QrDesignConfig(),
            size = 400
        )
        dialogBinding.ivDetailQr.setImageBitmap(qrBitmap)

        dialogBinding.btnDetailOpen.setOnClickListener {
            com.example.qrcodescanner.domain.util.ActionUtils.openPayload(requireContext(), item.content)
            dialog.dismiss()
        }

        dialogBinding.btnDetailCopy.setOnClickListener {
            val clipboard = requireContext().getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
            val clip = android.content.ClipData.newPlainText("QR Payload", item.content)
            clipboard.setPrimaryClip(clip)
            com.example.qrcodescanner.domain.util.ToastUtils.showToast(requireContext(), "Copied to clipboard", R.drawable.ic_copy)
            dialog.dismiss()
        }

        dialogBinding.btnDetailShare.setOnClickListener {
            dialog.dismiss()
            val uri = com.example.qrcodescanner.domain.export.Exporter.exportBitmap(
                requireContext(),
                qrBitmap,
                com.example.qrcodescanner.domain.export.ExportFormat.PNG
            )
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
