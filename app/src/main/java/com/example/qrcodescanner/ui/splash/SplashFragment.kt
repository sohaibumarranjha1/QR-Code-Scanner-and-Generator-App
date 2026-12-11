package com.example.qrcodescanner.ui.splash

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.fragment.app.Fragment
import com.example.qrcodescanner.MainActivity
import com.example.qrcodescanner.R
import com.example.qrcodescanner.data.local.preferences.UserPreferencesRepository
import com.example.qrcodescanner.databinding.FragmentSplashBinding
import com.example.qrcodescanner.ui.language.LanguageFragment
import com.example.qrcodescanner.ui.home.DashboardFragment

class SplashFragment : Fragment() {

    private var _binding: FragmentSplashBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSplashBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? MainActivity)?.setBottomNavVisible(false)

        binding.ivSplashLogo.scaleX = 0.5f
        binding.ivSplashLogo.scaleY = 0.5f
        binding.ivSplashLogo.alpha = 0f
        binding.tvSplashTitle.alpha = 0f
        binding.tvSplashTagline.alpha = 0f

        binding.ivSplashLogo.animate()
            .scaleX(1.0f)
            .scaleY(1.0f)
            .alpha(1.0f)
            .rotation(360f)
            .setDuration(1100)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .start()

        binding.tvSplashTitle.animate()
            .alpha(1.0f)
            .setStartDelay(300)
            .setDuration(800)
            .start()

        binding.tvSplashTagline.animate()
            .alpha(1.0f)
            .setStartDelay(500)
            .setDuration(800)
            .start()

        Handler(Looper.getMainLooper()).postDelayed({
            if (isAdded) {
                checkFlowAndNavigate()
            }
        }, 1500)
    }

    private fun checkFlowAndNavigate() {
        val onboardingCompleted = UserPreferencesRepository.isOnboardingCompleted(requireContext())

        if (!onboardingCompleted) {
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, LanguageFragment())
                .commit()
        } else {
            (activity as? MainActivity)?.setBottomNavVisible(true)
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, DashboardFragment())
                .commit()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
