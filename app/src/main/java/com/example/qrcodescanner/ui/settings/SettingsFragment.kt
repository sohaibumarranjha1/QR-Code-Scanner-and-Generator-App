package com.example.qrcodescanner.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.qrcodescanner.R
import com.example.qrcodescanner.databinding.FragmentSettingsBinding
import com.example.qrcodescanner.domain.util.ToastUtils
import com.example.qrcodescanner.ui.language.LanguageFragment
import com.example.qrcodescanner.ui.main.MainViewModel
import com.example.qrcodescanner.ui.paywall.PaywallFragment
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.launch

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSettingsUpgrade.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, PaywallFragment())
                .addToBackStack(null)
                .commit()
        }

        binding.btnSettingLanguage.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, LanguageFragment())
                .addToBackStack(null)
                .commit()
        }

        binding.btnSettingTheme.setOnClickListener {
            showThemeDialog()
        }

        binding.btnClearHistory.setOnClickListener {
            showClearHistoryDialog()
        }

        setupAppLock()
        observePreferences()
    }

    private fun setupAppLock() {
        binding.switchAppLock.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                val biometricManager = BiometricManager.from(requireContext())
                if (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL) == BiometricManager.BIOMETRIC_SUCCESS) {
                    val executor = ContextCompat.getMainExecutor(requireContext())
                    val biometricPrompt = BiometricPrompt(this, executor,
                        object : BiometricPrompt.AuthenticationCallback() {
                            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                                super.onAuthenticationSucceeded(result)
                                ToastUtils.showToast(requireContext(), "App Lock Enabled & Verified", R.drawable.ic_security_shield)
                                viewLifecycleOwner.lifecycleScope.launch {
                                    viewModel.repository.userPreferences.setAppLock(true)
                                }
                            }
                            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                                super.onAuthenticationError(errorCode, errString)
                                binding.switchAppLock.isChecked = false
                                ToastUtils.showToast(requireContext(), "Authentication failed: $errString", R.drawable.ic_close)
                            }
                        })

                    val promptInfo = BiometricPrompt.PromptInfo.Builder()
                        .setTitle("Aperture App Lock")
                        .setSubtitle("Authenticate using your fingerprint or face ID")
                        .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL)
                        .build()

                    biometricPrompt.authenticate(promptInfo)
                } else {
                    binding.switchAppLock.isChecked = false
                    ToastUtils.showToast(requireContext(), "Biometric security not available on this device", R.drawable.ic_close)
                }
            } else {
                viewLifecycleOwner.lifecycleScope.launch {
                    viewModel.repository.userPreferences.setAppLock(false)
                }
                ToastUtils.showToast(requireContext(), "App Lock Disabled", R.drawable.ic_check)
            }
        }
    }

    private fun observePreferences() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.isProEntitled.collect { isPro ->
                        if (isPro) {
                            binding.tvSettingsProTitle.text = getString(R.string.pro_active)
                            binding.btnSettingsUpgrade.visibility = View.GONE
                        } else {
                            binding.tvSettingsProTitle.text = getString(R.string.pro_card_title)
                            binding.btnSettingsUpgrade.visibility = View.VISIBLE
                        }
                    }
                }
                launch {
                    viewModel.themeFlow.collect { theme ->
                        binding.tvSettingCurrentTheme.text = when (theme) {
                            "LIGHT" -> getString(R.string.theme_light)
                            "SYSTEM" -> getString(R.string.theme_system)
                            else -> getString(R.string.theme_dark)
                        }
                    }
                }
                launch {
                    viewModel.repository.userPreferences.languageFlow.collect { langCode ->
                        binding.tvSettingCurrentLang.text = when (langCode) {
                            "ur" -> "Urdu (اردو)"
                            "hi" -> "Hindi (हिन्दी)"
                            "ar" -> "Arabic (العربية)"
                            "es" -> "Spanish (Español)"
                            "fr" -> "French (Français)"
                            "de" -> "German (Deutsch)"
                            else -> "English"
                        }
                    }
                }
            }
        }
    }

    private fun showThemeDialog() {
        val bottomSheet = BottomSheetDialog(requireContext())
        val dialogView = layoutInflater.inflate(R.layout.dialog_theme_selector, null)
        bottomSheet.setContentView(dialogView)

        val optionDark = dialogView.findViewById<View>(R.id.option_dark)
        val optionLight = dialogView.findViewById<View>(R.id.option_light)
        val optionSystem = dialogView.findViewById<View>(R.id.option_system)

        val radioDark = dialogView.findViewById<RadioButton>(R.id.radio_dark)
        val radioLight = dialogView.findViewById<RadioButton>(R.id.radio_light)
        val radioSystem = dialogView.findViewById<RadioButton>(R.id.radio_system)

        val currentNightMode = AppCompatDelegate.getDefaultNightMode()
        val isLight = currentNightMode == AppCompatDelegate.MODE_NIGHT_NO
        val isSystem = currentNightMode == AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM

        fun updateSelection(selected: Int) {
            radioDark.isChecked = selected == 0
            radioLight.isChecked = selected == 1
            radioSystem.isChecked = selected == 2

            optionDark.setBackgroundResource(if (selected == 0) R.drawable.bg_card_gold_border else R.drawable.bg_card_dark)
            optionLight.setBackgroundResource(if (selected == 1) R.drawable.bg_card_gold_border else R.drawable.bg_card_dark)
            optionSystem.setBackgroundResource(if (selected == 2) R.drawable.bg_card_gold_border else R.drawable.bg_card_dark)
        }

        updateSelection(
            when {
                isLight -> 1
                isSystem -> 2
                else -> 0
            }
        )

        optionDark.setOnClickListener {
            updateSelection(0)
            viewModel.setTheme("DARK")
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            ToastUtils.showToast(requireContext(), "Theme set to Dark (Default)", R.drawable.ic_check)
            bottomSheet.dismiss()
        }

        optionLight.setOnClickListener {
            updateSelection(1)
            viewModel.setTheme("LIGHT")
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            ToastUtils.showToast(requireContext(), "Theme set to Light", R.drawable.ic_check)
            bottomSheet.dismiss()
        }

        optionSystem.setOnClickListener {
            updateSelection(2)
            viewModel.setTheme("SYSTEM")
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
            ToastUtils.showToast(requireContext(), "Theme set to System Default", R.drawable.ic_check)
            bottomSheet.dismiss()
        }

        bottomSheet.show()
    }

    private fun showClearHistoryDialog() {
        val builder = AlertDialog.Builder(requireContext(), R.style.Theme_QRCodeScanner)
        builder.setTitle(R.string.clear_history)
        builder.setMessage("Are you sure you want to delete all history records? This action cannot be undone.")
        builder.setPositiveButton("Clear All") { _, _ ->
            viewModel.clearAllHistory()
            ToastUtils.showToast(requireContext(), "History cleared successfully", R.drawable.ic_trash)
        }
        builder.setNegativeButton("Cancel", null)
        val dialog = builder.create()
        dialog.setOnShowListener {
            dialog.findViewById<TextView>(android.R.id.message)?.setTextColor(requireContext().getColor(R.color.text_secondary))
        }
        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
