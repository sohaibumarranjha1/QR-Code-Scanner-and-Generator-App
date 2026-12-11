package com.example.qrcodescanner.ui.language

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.qrcodescanner.R
import com.example.qrcodescanner.data.local.preferences.UserPreferencesRepository
import com.example.qrcodescanner.databinding.FragmentLanguageBinding
import com.example.qrcodescanner.ui.main.MainViewModel
import com.example.qrcodescanner.ui.paywall.PaywallFragment

class LanguageFragment : Fragment() {

    private var _binding: FragmentLanguageBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels()
    private lateinit var adapter: LanguageAdapter

    private val allLanguages = listOf(
        LanguageItem("en", "English", "English (US)", "🇬🇧"),
        LanguageItem("ur", "Urdu", "اردو", "🇵🇰", isRtl = true),
        LanguageItem("hi", "Hindi", "हिन्दी", "🇮🇳"),
        LanguageItem("ar", "Arabic", "العربية", "🇸🇦", isRtl = true),
        LanguageItem("es", "Spanish", "Español", "🇪🇸"),
        LanguageItem("fr", "French", "Français", "🇫🇷"),
        LanguageItem("de", "German", "Deutsch", "🇩🇪")
    )

    private var selectedCode = "en"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLanguageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        selectedCode = UserPreferencesRepository.getSavedLanguage(requireContext())

        adapter = LanguageAdapter(allLanguages, selectedCode) { selected ->
            selectedCode = selected.code
        }

        binding.rvLanguages.layoutManager = LinearLayoutManager(requireContext())
        binding.rvLanguages.adapter = adapter

        binding.etLanguageSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString()?.lowercase().orEmpty()
                val filtered = allLanguages.filter {
                    it.name.lowercase().contains(query) || it.nativeName.lowercase().contains(query)
                }
                adapter.updateData(filtered, selectedCode)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.btnLanguageContinue.setOnClickListener {
            UserPreferencesRepository.saveLanguageSync(requireContext(), selectedCode)
            UserPreferencesRepository.setOnboardingCompletedSync(requireContext(), true)
            viewModel.setLanguage(selectedCode)
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(selectedCode))
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, PaywallFragment())
                .commit()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
