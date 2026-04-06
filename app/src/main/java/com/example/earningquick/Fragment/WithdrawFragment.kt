package com.example.earningquick.Fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.earningquick.R
import com.example.earningquick.databinding.FragmentWithdrawBinding
import com.example.earningquick.viewmodel.MainViewModel

class WithdrawFragment : Fragment() {
    private val binding: FragmentWithdrawBinding by lazy {
        FragmentWithdrawBinding.inflate(layoutInflater)
    }
    private val viewModel: MainViewModel by activityViewModels()
    private var selectedPaymentMethod: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.coins.observe(viewLifecycleOwner) {
            // Optionally, you can display the current coin balance to the user
        }

        binding.googlePayIcon.setOnClickListener { selectPaymentMethod("Google Pay") }
        binding.phonePeIcon.setOnClickListener { selectPaymentMethod("PhonePe") }
        binding.paytmIcon.setOnClickListener { selectPaymentMethod("Paytm") }

        binding.convertButton.setOnClickListener { convertCoins() }

        binding.backToHomeButton.setOnClickListener {
            findNavController().navigate(R.id.action_home)
        }
    }

    private fun selectPaymentMethod(method: String) {
        selectedPaymentMethod = method
        // You can add visual feedback for the selected method, e.g., changing the background
        binding.googlePayIcon.setBackgroundResource(if (method == "Google Pay") R.drawable.selected_payment_bg else 0)
        binding.phonePeIcon.setBackgroundResource(if (method == "PhonePe") R.drawable.selected_payment_bg else 0)
        binding.paytmIcon.setBackgroundResource(if (method == "Paytm") R.drawable.selected_payment_bg else 0)
    }

    private fun convertCoins() {
        val amountStr = binding.withdrawalAmount.text.toString()
        val phoneStr = binding.phoneNumberInput.text.toString()

        if (amountStr.isNotEmpty() && phoneStr.isNotEmpty() && selectedPaymentMethod != null) {
            val amount = amountStr.toInt()
            val currentCoins = viewModel.coins.value ?: 0
            if (amount > 0 && amount <= currentCoins) {
                viewModel.withdrawCoins(amount)
                binding.conversionStatusText.text = "$amount coins successfully converted via $selectedPaymentMethod!"
                binding.conversionStatusText.visibility = View.VISIBLE

                // Disable further interaction
                binding.withdrawalAmount.isEnabled = false
                binding.phoneNumberInput.isEnabled = false
                binding.convertButton.isEnabled = false
            } else {
                showError("Invalid amount")
            }
        } else {
            showError("Please fill all fields and select a payment method")
        }
    }

    private fun showError(message: String) {
        binding.conversionStatusText.text = message
        binding.conversionStatusText.setTextColor(resources.getColor(android.R.color.holo_red_dark))
        binding.conversionStatusText.visibility = View.VISIBLE
    }
}
