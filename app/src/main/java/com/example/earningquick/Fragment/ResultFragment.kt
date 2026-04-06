package com.example.earningquick.Fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import com.example.earningquick.R
import com.example.earningquick.databinding.FragmentResultBinding

class ResultFragment : Fragment() {

    private val binding: FragmentResultBinding by lazy {
        FragmentResultBinding.inflate(layoutInflater)
    }

    private var coinsEarned = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val score = requireArguments().getInt("score")
        val totalQuestions = requireArguments().getInt("totalQuestions")

        coinsEarned = score * 10
        binding.resultText.text = "You scored $score out of $totalQuestions"
        binding.coinsEarnedText.text = "Coins Earned: $coinsEarned"

        binding.redeemButton.setOnClickListener { redeemCoins() }

        binding.backToHomeButton.setOnClickListener {
            findNavController().navigate(R.id.action_home)
        }
    }

    private fun redeemCoins() {
        val amountStr = binding.withdrawalAmount.text.toString()

        if (amountStr.isNotEmpty()) {
            val amount = amountStr.toInt()
            if (amount > 0 && amount <= coinsEarned) {
                // TODO: Implement actual coin deduction from user's total
                // For now, we'll just show a success message
                binding.conversionStatusText.text = "$amount coins successfully converted!"
                binding.conversionStatusText.visibility = View.VISIBLE

                // Disable further interaction
                binding.withdrawalAmount.isEnabled = false
                binding.redeemButton.isEnabled = false

                // Update remaining coins
                coinsEarned -= amount
                binding.coinsEarnedText.text = "Coins Earned: $coinsEarned"

            } else {
                showError("Invalid amount")
            }
        } else {
            showError("Please enter an amount")
        }
    }

    private fun showError(message: String) {
        binding.conversionStatusText.text = message
        binding.conversionStatusText.setTextColor(resources.getColor(android.R.color.holo_red_dark))
        binding.conversionStatusText.visibility = View.VISIBLE
    }
}
