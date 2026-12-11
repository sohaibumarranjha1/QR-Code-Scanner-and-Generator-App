package com.example.qrcodescanner.ui.customization

import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.qrcodescanner.R
import com.example.qrcodescanner.databinding.FragmentCustomizationBinding
import com.example.qrcodescanner.domain.export.ExportFormat
import com.example.qrcodescanner.domain.export.Exporter
import com.example.qrcodescanner.domain.generator.BarcodeGenerator
import com.example.qrcodescanner.domain.generator.QrGenerator
import com.example.qrcodescanner.domain.util.ToastUtils
import com.example.qrcodescanner.domain.model.EyeStyle
import com.example.qrcodescanner.domain.model.FrameStyle
import com.example.qrcodescanner.domain.model.LogoType
import com.example.qrcodescanner.domain.model.PatternStyle
import com.example.qrcodescanner.domain.model.QrDesignConfig
import com.example.qrcodescanner.ui.main.MainViewModel
import kotlinx.coroutines.launch

class CustomizationFragment : Fragment() {

    private var _binding: FragmentCustomizationBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels()
    private var currentConfig = QrDesignConfig()
    private var selectedFormat = ExportFormat.PNG

    private val logoPickerLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            try {
                val inputStream = requireContext().contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                if (bitmap != null) {
                    currentConfig = currentConfig.copy(logoType = LogoType.CUSTOM, logoBitmap = bitmap)
                    renderPreview(viewModel.createPayloadContent.value)
                    ToastUtils.showToast(requireContext(), "Custom gallery logo embedded!", R.drawable.ic_check)
                }
            } catch (_: Exception) {
                ToastUtils.showToast(requireContext(), "Failed to load custom logo", R.drawable.ic_close)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCustomizationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnCustomizerBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        setupTabs()
        setupExportFormatChips()
        observeSetup()

        binding.btnSaveAndExport.setOnClickListener {
            exportCurrentCode()
        }
    }

    private fun observeSetup() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.createPayloadContent.collect { content ->
                        renderPreview(content)
                    }
                }
            }
        }
    }

    private fun renderPreview(content: String) {
        val type = viewModel.selectedTypeForCreate.value
        val bitmap = if (type.isBarcode) {
            BarcodeGenerator.generateBarcode(content, type, 700, 280)
        } else {
            QrGenerator.generate(content, currentConfig, 700)
        }
        binding.ivQrLivePreview.setImageBitmap(bitmap)

        // Calculate contrast safety
        val ratio = QrGenerator.calculateContrastRatio(currentConfig.fgColor, currentConfig.bgColor)
        binding.tvContrastRatioLabel.text = "Scan-safe contrast %.1f:1".format(ratio)

        if (ratio >= 4.5f) {
            binding.tvContrastRatioLabel.setTextColor(requireContext().getColor(R.color.status_safe))
            binding.ivContrastIcon.setImageResource(R.drawable.ic_check)
            binding.ivContrastIcon.setColorFilter(requireContext().getColor(R.color.status_safe))
        } else {
            binding.tvContrastRatioLabel.setTextColor(requireContext().getColor(R.color.status_danger))
            binding.ivContrastIcon.setImageResource(R.drawable.ic_close)
            binding.ivContrastIcon.setColorFilter(requireContext().getColor(R.color.status_danger))
        }
    }

    private fun setupTabs() {
        binding.swatchGoldDark.setOnClickListener {
            currentConfig = currentConfig.copy(
                fgColor = Color.parseColor("#F2BD4A"),
                bgColor = Color.parseColor("#0D0D0B"),
                eyeColor = Color.parseColor("#F2BD4A")
            )
            renderPreview(viewModel.createPayloadContent.value)
        }

        binding.swatchBlackWhite.setOnClickListener {
            currentConfig = currentConfig.copy(
                fgColor = Color.parseColor("#000000"),
                bgColor = Color.parseColor("#FFFFFF"),
                eyeColor = Color.parseColor("#000000")
            )
            renderPreview(viewModel.createPayloadContent.value)
        }

        binding.swatchGoldWhite.setOnClickListener {
            currentConfig = currentConfig.copy(
                fgColor = Color.parseColor("#8C6618"),
                bgColor = Color.parseColor("#FFFFFF"),
                eyeColor = Color.parseColor("#F2BD4A")
            )
            renderPreview(viewModel.createPayloadContent.value)
        }

        binding.btnCustomRgbColor.setOnClickListener {
            showRgbColorPicker()
        }

        // Tab click handlers
        val tabs = listOf(
            binding.tabCustomColour,
            binding.tabCustomPattern,
            binding.tabCustomEyes,
            binding.tabCustomLogo,
            binding.tabCustomFrame
        )

        tabs.forEachIndexed { index, tabView ->
            tabView.setOnClickListener {
                tabs.forEach { t ->
                    t.setBackgroundResource(R.drawable.bg_chip_unselected)
                    t.setTextColor(requireContext().getColor(R.color.text_secondary))
                }
                tabView.setBackgroundResource(R.drawable.bg_chip_selected)
                tabView.setTextColor(requireContext().getColor(R.color.text_on_gold))

                applyTabOption(index)
            }
        }
    }

    private fun showRgbColorPicker() {
        val colors = arrayOf(
            "Luxury Gold (#F2BD4A)",
            "Electric Blue (#0A84FF)",
            "Emerald Green (#34C759)",
            "Ruby Red (#FF3B30)",
            "Velvet Purple (#AF52DE)",
            "Midnight Silver (#E5E5EA)"
        )
        val hexCodes = arrayOf("#F2BD4A", "#0A84FF", "#34C759", "#FF3B30", "#AF52DE", "#E5E5EA")

        androidx.appcompat.app.AlertDialog.Builder(requireContext(), R.style.Theme_QRCodeScanner)
            .setTitle("Choose Custom RGB Color")
            .setItems(colors) { _, which ->
                val chosenColor = Color.parseColor(hexCodes[which])
                currentConfig = currentConfig.copy(fgColor = chosenColor, eyeColor = chosenColor)
                renderPreview(viewModel.createPayloadContent.value)
                ToastUtils.showToast(requireContext(), "Custom RGB Color Applied!", R.drawable.ic_check)
            }
            .show()
    }

    private fun applyTabOption(tabIndex: Int) {
        when (tabIndex) {
            0 -> {
                binding.tvToolOptionLabel.text = "Preset Luxury Colors"
            }
            1 -> {
                binding.tvToolOptionLabel.text = "Pattern: Dots / Rounded / Smooth"
                currentConfig = currentConfig.copy(patternStyle = PatternStyle.DOTS)
                renderPreview(viewModel.createPayloadContent.value)
            }
            2 -> {
                binding.tvToolOptionLabel.text = "Eye Style: Rounded / Circle Ring"
                currentConfig = currentConfig.copy(eyeStyle = EyeStyle.CIRCLE)
                renderPreview(viewModel.createPayloadContent.value)
            }
            3 -> {
                binding.tvToolOptionLabel.text = "Logo: Gallery Upload / Brand Logo"
                androidx.appcompat.app.AlertDialog.Builder(requireContext(), R.style.Theme_QRCodeScanner)
                    .setTitle("Select Logo Style")
                    .setItems(arrayOf("Aperture Brand Logo", "Upload Custom Logo from Gallery")) { _, which ->
                        if (which == 0) {
                            val logo = BitmapFactory.decodeResource(resources, R.drawable.ic_aperture_logo)
                            currentConfig = currentConfig.copy(logoType = LogoType.APERTURE, logoBitmap = logo)
                            renderPreview(viewModel.createPayloadContent.value)
                        } else {
                            logoPickerLauncher.launch("image/*")
                        }
                    }
                    .show()
            }
            4 -> {
                binding.tvToolOptionLabel.text = "Frame: Scan Me Badge"
                currentConfig = currentConfig.copy(frameStyle = FrameStyle.HEADER_FOOTER, frameText = "SCAN ME")
                renderPreview(viewModel.createPayloadContent.value)
            }
        }
    }

    private fun setupExportFormatChips() {
        val formatMap = mapOf(
            binding.chipFmtPng to ExportFormat.PNG,
            binding.chipFmtJpg to ExportFormat.JPG,
            binding.chipFmtSvg to ExportFormat.SVG,
            binding.chipFmtPdf to ExportFormat.PDF
        )

        formatMap.forEach { (chipView, format) ->
            chipView.setOnClickListener {
                selectedFormat = format
                formatMap.keys.forEach { chip ->
                    chip.setBackgroundResource(R.drawable.bg_chip_unselected)
                    chip.setTextColor(requireContext().getColor(R.color.text_secondary))
                }
                chipView.setBackgroundResource(R.drawable.bg_chip_selected)
                chipView.setTextColor(requireContext().getColor(R.color.text_on_gold))
            }
        }
    }

    private fun exportCurrentCode() {
        val content = viewModel.createPayloadContent.value
        val type = viewModel.selectedTypeForCreate.value

        val bitmap = if (type.isBarcode) {
            BarcodeGenerator.generateBarcode(content, type, 800, 320)
        } else {
            QrGenerator.generate(content, currentConfig, 800)
        }

        val uri = Exporter.exportBitmap(requireContext(), bitmap, selectedFormat)
        if (uri != null) {
            ToastUtils.showToast(requireContext(), "Exported ${selectedFormat.name} successfully!", R.drawable.ic_check)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                val mimeType = when (selectedFormat) {
                    ExportFormat.PNG -> "image/png"
                    ExportFormat.JPG -> "image/jpeg"
                    ExportFormat.SVG -> "image/svg+xml"
                    ExportFormat.PDF -> "application/pdf"
                }
                this.type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(shareIntent, "Export & Share Code"))
        } else {
            ToastUtils.showToast(requireContext(), "Export failed", R.drawable.ic_close)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
