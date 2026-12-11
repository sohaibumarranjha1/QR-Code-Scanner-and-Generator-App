package com.example.qrcodescanner.ui.generator

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.example.qrcodescanner.R
import com.example.qrcodescanner.databinding.FragmentCreateBinding
import com.example.qrcodescanner.domain.generator.QrGenerator
import com.example.qrcodescanner.domain.model.QrCategory
import com.example.qrcodescanner.domain.model.QrDesignConfig
import com.example.qrcodescanner.domain.model.QrType
import com.example.qrcodescanner.domain.util.ToastUtils
import com.example.qrcodescanner.ui.customization.CustomizationFragment
import com.example.qrcodescanner.ui.main.MainViewModel

class CreateFragment : Fragment() {

    private var _binding: FragmentCreateBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels()
    private lateinit var adapter: CreateShortcutAdapter

    private val allTypes = QrType.values().toList()
    private var selectedCategory: QrCategory? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCreateBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = CreateShortcutAdapter(allTypes) { selectedType ->
            showCreationDialog(selectedType)
        }

        binding.rvCreateTypes.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvCreateTypes.adapter = adapter

        setupCategoryChips()
    }

    private fun setupCategoryChips() {
        val chipsMap = mapOf(
            binding.chipCatAll to null,
            binding.chipCatLinks to QrCategory.LINKS,
            binding.chipCatPeople to QrCategory.PEOPLE,
            binding.chipCatConnect to QrCategory.CONNECT,
            binding.chipCatSocial to QrCategory.SOCIAL,
            binding.chipCatBarcodes to QrCategory.BARCODES
        )

        chipsMap.forEach { (chipView, category) ->
            chipView.setOnClickListener {
                selectedCategory = category
                chipsMap.keys.forEach { chip ->
                    chip.setBackgroundResource(R.drawable.bg_chip_unselected)
                    chip.setTextColor(requireContext().getColor(R.color.text_secondary))
                }
                chipView.setBackgroundResource(R.drawable.bg_chip_selected)
                chipView.setTextColor(requireContext().getColor(R.color.text_on_gold))

                val filtered = if (category == null) allTypes else allTypes.filter { it.category == category }
                adapter.updateData(filtered)
            }
        }
    }

    private fun showCreationDialog(qrType: QrType) {
        if (qrType == QrType.PAYMENT) {
            showPaymentCreationDialog(qrType)
            return
        }

        val builder = AlertDialog.Builder(requireContext(), R.style.Theme_QRCodeScanner)

        val dialogView = layoutInflater.inflate(R.layout.dialog_qr_detail, null)
        val titleTv = dialogView.findViewById<TextView>(R.id.tv_detail_title)
        val contentTv = dialogView.findViewById<TextView>(R.id.tv_detail_content)
        val qrIv = dialogView.findViewById<ImageView>(R.id.iv_detail_qr)

        val nameEt = EditText(requireContext()).apply {
            setTextColor(requireContext().getColor(R.color.text_primary))
            setBackgroundResource(R.drawable.bg_edit_text)
            setPadding(32, 24, 32, 24)
            setText("")
            textSize = 14f
        }

        val parentLayout = dialogView as LinearLayout
        val nameLabel = TextView(requireContext()).apply {
            text = "QR Name / Title"
            setTextColor(requireContext().getColor(R.color.gold_primary))
            textSize = 12f
            setPadding(0, 12, 0, 4)
        }

        parentLayout.addView(nameLabel, 2)
        parentLayout.addView(nameEt, 3)

        val isSocial = qrType.category == QrCategory.SOCIAL
        val isWhatsApp = qrType == QrType.WHATSAPP

        val countryDropdown = if (isWhatsApp) {
            AutoCompleteTextView(requireContext()).apply {
                setTextColor(requireContext().getColor(R.color.text_primary))
                setBackgroundResource(R.drawable.bg_edit_text)
                setPadding(32, 24, 32, 24)
                textSize = 14f
                setText("+92 (Pakistan)", false)
                val countryCodes = arrayOf(
                    "+92 (Pakistan)", "+1 (USA / Canada)", "+44 (UK)", "+91 (India)",
                    "+971 (UAE)", "+966 (Saudi Arabia)", "+61 (Australia)", "+49 (Germany)",
                    "+33 (France)", "+81 (Japan)", "+86 (China)", "+55 (Brazil)",
                    "+52 (Mexico)", "+27 (South Africa)", "+39 (Italy)", "+34 (Spain)",
                    "+7 (Russia)", "+82 (South Korea)", "+62 (Indonesia)", "+63 (Philippines)",
                    "+60 (Malaysia)", "+65 (Singapore)", "+90 (Turkey)", "+20 (Egypt)"
                )
                setAdapter(ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, countryCodes))
                threshold = 0
                setOnClickListener { showDropDown() }
                setOnFocusChangeListener { _, hasFocus -> if (hasFocus) showDropDown() }
            }
        } else null

        val countryLabel = if (isWhatsApp) {
            TextView(requireContext()).apply {
                text = "Select Country Code"
                setTextColor(requireContext().getColor(R.color.gold_primary))
                textSize = 12f
                setPadding(0, 12, 0, 4)
            }
        } else null

        val inputEt = EditText(requireContext()).apply {
            setTextColor(requireContext().getColor(R.color.text_primary))
            setBackgroundResource(R.drawable.bg_edit_text)
            setPadding(32, 24, 32, 24)
            hint = if (isWhatsApp) "Phone Number (e.g. 3001234567)" else ""
            setHintTextColor(requireContext().getColor(R.color.text_muted))
            setText("")
            textSize = 14f
        }

        val payloadLabel = TextView(requireContext()).apply {
            text = when {
                isWhatsApp -> "Phone Number"
                isSocial -> "Username / Handle (e.g. your_username)"
                else -> "Payload Content"
            }
            setTextColor(requireContext().getColor(R.color.gold_primary))
            textSize = 12f
            setPadding(0, 12, 0, 4)
        }

        if (countryDropdown != null && countryLabel != null) {
            parentLayout.addView(countryLabel, 4)
            parentLayout.addView(countryDropdown, 5)
            parentLayout.addView(payloadLabel, 6)
            parentLayout.addView(inputEt, 7)
        } else {
            parentLayout.addView(payloadLabel, 4)
            parentLayout.addView(inputEt, 5)
        }

        titleTv.text = "Create ${qrType.title}"
        contentTv.visibility = View.GONE
        qrIv.visibility = View.GONE

        val generateBtn = dialogView.findViewById<Button>(R.id.btn_detail_open)
        generateBtn.text = "Generate QR Code"

        val copyBtn = dialogView.findViewById<ImageView>(R.id.btn_detail_copy)
        val shareBtn = dialogView.findViewById<ImageView>(R.id.btn_detail_share)
        val deleteBtn = dialogView.findViewById<ImageView>(R.id.btn_detail_delete)

        builder.setView(dialogView)
        val alertDialog = builder.create()

        generateBtn.setOnClickListener {
            val qrName = nameEt.text.toString().trim().ifBlank { qrType.title }
            val rawContent = inputEt.text.toString().trim()
            if (rawContent.isBlank() && !isWhatsApp) {
                ToastUtils.showToast(requireContext(), "Please enter valid content", R.drawable.ic_close)
                return@setOnClickListener
            }

            val content = when {
                isWhatsApp -> {
                    val phoneDigits = rawContent.filter { it.isDigit() }.removePrefix("0")
                    if (phoneDigits.isBlank()) {
                        ToastUtils.showToast(requireContext(), "Please enter a valid phone number", R.drawable.ic_close)
                        return@setOnClickListener
                    }
                    val codeStr = countryDropdown?.text.toString().trim()
                    val countryDigits = codeStr.filter { it.isDigit() }.ifBlank { "92" }
                    "https://wa.me/$countryDigits$phoneDigits"
                }
                isSocial -> {
                    getSocialUrl(qrType, rawContent)
                }
                else -> rawContent
            }

            ToastUtils.showToast(requireContext(), "QR code created successfully", R.drawable.ic_check)

            viewModel.setCreateSetup(qrType, content)
            viewModel.saveQrItem(
                title = qrName,
                content = content,
                type = qrType,
                isCreated = true
            )

            nameLabel.visibility = View.GONE
            nameEt.visibility = View.GONE
            payloadLabel.visibility = View.GONE
            inputEt.visibility = View.GONE
            countryLabel?.visibility = View.GONE
            countryDropdown?.visibility = View.GONE

            generateBtn.text = "Customize in Studio"
            qrIv.visibility = View.VISIBLE
            contentTv.visibility = View.VISIBLE
            contentTv.text = "$qrName\n$content"
            titleTv.text = qrName

            val qrBitmap = QrGenerator.generate(content, QrDesignConfig(), 400)
            qrIv.setImageBitmap(qrBitmap)

            copyBtn.setOnClickListener {
                val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("QR Content", content)
                clipboard.setPrimaryClip(clip)
                ToastUtils.showToast(requireContext(), "Copied to clipboard", R.drawable.ic_copy)
            }

            shareBtn.setOnClickListener {
                try {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        putExtra(Intent.EXTRA_TEXT, content)
                        type = "text/plain"
                    }
                    startActivity(Intent.createChooser(shareIntent, "Share QR Content"))
                } catch (e: Exception) {
                    ToastUtils.showToast(requireContext(), "Share failed: ${e.message}", R.drawable.ic_close)
                }
            }

            deleteBtn.setOnClickListener {
                alertDialog.dismiss()
                ToastUtils.showToast(requireContext(), "Deleted item", R.drawable.ic_trash)
            }

            generateBtn.setOnClickListener {
                alertDialog.dismiss()
                parentFragmentManager.beginTransaction()
                    .replace(R.id.nav_host_fragment, CustomizationFragment())
                    .addToBackStack(null)
                    .commit()
            }
        }

        alertDialog.show()
    }

    private fun showPaymentCreationDialog(qrType: QrType) {
        val builder = AlertDialog.Builder(requireContext(), R.style.Theme_QRCodeScanner)
        val dialogView = layoutInflater.inflate(R.layout.dialog_qr_detail, null)
        val titleTv = dialogView.findViewById<TextView>(R.id.tv_detail_title)
        val contentTv = dialogView.findViewById<TextView>(R.id.tv_detail_content)
        val qrIv = dialogView.findViewById<ImageView>(R.id.iv_detail_qr)

        val nameEt = EditText(requireContext()).apply {
            setTextColor(requireContext().getColor(R.color.text_primary))
            setBackgroundResource(R.drawable.bg_edit_text)
            setPadding(32, 24, 32, 24)
            setText("Bank Payment")
            textSize = 14f
        }

        val banks = arrayOf(
            "EasyPaisa", "JazzCash", "SadaPay", "NayaPay",
            "Meezan Bank", "Habib Bank Limited (HBL)", "Bank Alfalah",
            "United Bank Limited (UBL)", "Muslim Commercial Bank (MCB)",
            "Allied Bank Limited (ABL)", "Faysal Bank", "Bank of Punjab (BOP)",
            "Askari Bank", "JS Bank", "Soneri Bank", "Dubai Islamic Bank (DIB)",
            "Bank Al-Habib", "Standard Chartered Pakistan"
        )
        val bankDropdown = AutoCompleteTextView(requireContext()).apply {
            setTextColor(requireContext().getColor(R.color.text_primary))
            setBackgroundResource(R.drawable.bg_edit_text)
            setPadding(32, 24, 32, 24)
            textSize = 14f
            hint = "Select Bank / Wallet"
            setHintTextColor(requireContext().getColor(R.color.text_muted))
            setAdapter(ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, banks))
            threshold = 0
            setOnClickListener { showDropDown() }
            setOnFocusChangeListener { _, hasFocus -> if (hasFocus) showDropDown() }
        }

        val accountEt = EditText(requireContext()).apply {
            setTextColor(requireContext().getColor(R.color.text_primary))
            setBackgroundResource(R.drawable.bg_edit_text)
            setPadding(32, 24, 32, 24)
            hint = "Account Number / IBAN / Phone"
            setHintTextColor(requireContext().getColor(R.color.text_muted))
            textSize = 14f
        }

        titleTv.text = "Create ${qrType.title}"
        contentTv.visibility = View.GONE
        qrIv.visibility = View.GONE

        val parentLayout = dialogView as LinearLayout
        val nameLabel = TextView(requireContext()).apply {
            text = "QR Name / Title"
            setTextColor(requireContext().getColor(R.color.gold_primary))
            textSize = 12f
            setPadding(0, 12, 0, 4)
        }
        val bankLabel = TextView(requireContext()).apply {
            text = "Select Bank / Wallet"
            setTextColor(requireContext().getColor(R.color.gold_primary))
            textSize = 12f
            setPadding(0, 12, 0, 4)
        }
        val accountLabel = TextView(requireContext()).apply {
            text = "Account Number / IBAN"
            setTextColor(requireContext().getColor(R.color.gold_primary))
            textSize = 12f
            setPadding(0, 12, 0, 4)
        }

        parentLayout.addView(nameLabel, 2)
        parentLayout.addView(nameEt, 3)
        parentLayout.addView(bankLabel, 4)
        parentLayout.addView(bankDropdown, 5)
        parentLayout.addView(accountLabel, 6)
        parentLayout.addView(accountEt, 7)

        val generateBtn = dialogView.findViewById<Button>(R.id.btn_detail_open)
        generateBtn.text = "Generate QR Code"

        val copyBtn = dialogView.findViewById<ImageView>(R.id.btn_detail_copy)
        val shareBtn = dialogView.findViewById<ImageView>(R.id.btn_detail_share)
        val deleteBtn = dialogView.findViewById<ImageView>(R.id.btn_detail_delete)

        builder.setView(dialogView)
        val alertDialog = builder.create()

        generateBtn.setOnClickListener {
            val qrName = nameEt.text.toString().trim().ifBlank { qrType.title }
            val selectedBank = bankDropdown.text.toString().trim()
            val accountNumber = accountEt.text.toString().trim()

            if (selectedBank.isBlank()) {
                ToastUtils.showToast(requireContext(), "Please select a bank or wallet", R.drawable.ic_close)
                return@setOnClickListener
            }
            if (accountNumber.isBlank()) {
                ToastUtils.showToast(requireContext(), "Please enter account number", R.drawable.ic_close)
                return@setOnClickListener
            }

            val content = "Bank: $selectedBank\nAccount: $accountNumber"
            ToastUtils.showToast(requireContext(), "QR code created successfully", R.drawable.ic_check)

            viewModel.setCreateSetup(qrType, content)
            viewModel.saveQrItem(title = qrName, content = content, type = qrType, isCreated = true)

            nameLabel.visibility = View.GONE
            nameEt.visibility = View.GONE
            bankLabel.visibility = View.GONE
            bankDropdown.visibility = View.GONE
            accountLabel.visibility = View.GONE
            accountEt.visibility = View.GONE

            generateBtn.text = "Customize in Studio"
            qrIv.visibility = View.VISIBLE
            contentTv.visibility = View.VISIBLE
            contentTv.text = "$qrName\n$content"
            titleTv.text = qrName

            val qrBitmap = QrGenerator.generate(content, QrDesignConfig(), 400)
            qrIv.setImageBitmap(qrBitmap)

            copyBtn.setOnClickListener {
                val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("QR Content", content))
                ToastUtils.showToast(requireContext(), "Copied to clipboard", R.drawable.ic_copy)
            }

            shareBtn.setOnClickListener {
                try {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        putExtra(Intent.EXTRA_TEXT, content)
                        type = "text/plain"
                    }
                    startActivity(Intent.createChooser(shareIntent, "Share QR Content"))
                } catch (e: Exception) {
                    ToastUtils.showToast(requireContext(), "Share failed: ${e.message}", R.drawable.ic_close)
                }
            }

            deleteBtn.setOnClickListener {
                alertDialog.dismiss()
                ToastUtils.showToast(requireContext(), "Deleted item", R.drawable.ic_trash)
            }

            generateBtn.setOnClickListener {
                alertDialog.dismiss()
                parentFragmentManager.beginTransaction()
                    .replace(R.id.nav_host_fragment, CustomizationFragment())
                    .addToBackStack(null)
                    .commit()
            }
        }

        alertDialog.show()
    }

    private fun getSocialUrl(type: QrType, username: String): String {
        val cleanUser = username.trim().removePrefix("@")
        return when (type) {
            QrType.INSTAGRAM -> "https://instagram.com/$cleanUser"
            QrType.FACEBOOK -> "https://facebook.com/$cleanUser"
            QrType.X -> "https://x.com/$cleanUser"
            QrType.LINKEDIN -> "https://linkedin.com/in/$cleanUser"
            QrType.TIKTOK -> "https://tiktok.com/@$cleanUser"
            QrType.YOUTUBE -> "https://youtube.com/@$cleanUser"
            QrType.TELEGRAM -> "https://t.me/$cleanUser"
            QrType.SNAPCHAT -> "https://snapchat.com/add/$cleanUser"
            QrType.GITHUB -> "https://github.com/$cleanUser"
            QrType.REDDIT -> "https://reddit.com/u/$cleanUser"
            QrType.PINTEREST -> "https://pinterest.com/$cleanUser"
            QrType.TWITCH -> "https://twitch.tv/$cleanUser"
            QrType.SPOTIFY -> "https://open.spotify.com/user/$cleanUser"
            QrType.THREADS -> "https://www.threads.net/@$cleanUser"
            else -> "https://instagram.com/$cleanUser"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
