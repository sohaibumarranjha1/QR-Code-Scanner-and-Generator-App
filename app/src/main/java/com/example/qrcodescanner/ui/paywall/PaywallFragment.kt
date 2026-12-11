package com.example.qrcodescanner.ui.paywall

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.qrcodescanner.MainActivity
import com.example.qrcodescanner.R
import com.example.qrcodescanner.databinding.FragmentPaywallBinding
import com.example.qrcodescanner.domain.util.ToastUtils
import com.example.qrcodescanner.ui.home.DashboardFragment
import com.example.qrcodescanner.ui.main.MainViewModel

class PaywallFragment : Fragment() {

    private var _binding: FragmentPaywallBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels()
    private var isAnnualSelected = true

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPaywallBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnPaywallClose.setOnClickListener {
            navigateToDashboard()
        }

        binding.cardPlanAnnual.setOnClickListener {
            selectAnnualPlan()
        }

        binding.cardPlanMonthly.setOnClickListener {
            selectMonthlyPlan()
        }

        binding.btnSubscribePro.setOnClickListener {
            ToastUtils.showToast(
                requireContext(),
                "Subscriptions will be available when Google Play Billing is connected.",
                R.drawable.ic_pro_badge
            )
        }

        binding.btnContinueFree.setOnClickListener {
            navigateToDashboard()
        }

        binding.btnRestorePurchase.setOnClickListener {
            ToastUtils.showToast(
                requireContext(),
                "No purchases found. Google Play Billing is not configured yet.",
                R.drawable.ic_close
            )
        }
    }

    private fun navigateToDashboard() {
        (activity as? MainActivity)?.setBottomNavVisible(true)
        parentFragmentManager.beginTransaction()
            .replace(R.id.nav_host_fragment, DashboardFragment())
            .commit()
    }

    private fun selectAnnualPlan() {
        isAnnualSelected = true
        binding.cardPlanAnnual.setBackgroundResource(R.drawable.bg_card_gold_border)
        binding.cardPlanMonthly.setBackgroundResource(R.drawable.bg_card_dark)
        binding.ivRadioAnnual.visibility = View.VISIBLE
        binding.ivRadioMonthly.visibility = View.GONE
    }

    private fun selectMonthlyPlan() {
        isAnnualSelected = false
        binding.cardPlanAnnual.setBackgroundResource(R.drawable.bg_card_dark)
        binding.cardPlanMonthly.setBackgroundResource(R.drawable.bg_card_gold_border)
        binding.ivRadioAnnual.visibility = View.GONE
        binding.ivRadioMonthly.visibility = View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
