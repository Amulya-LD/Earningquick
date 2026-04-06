package com.example.earningquick.Fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.Animation
import android.view.animation.DecelerateInterpolator
import android.view.animation.RotateAnimation
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.earningquick.R
import com.example.earningquick.databinding.FragmentSpinBinding
import com.example.earningquick.viewmodel.MainViewModel
import java.util.Random

class SpinFragment : Fragment() {

    private lateinit var binding: FragmentSpinBinding
    private val viewModel: MainViewModel by activityViewModels()
    private val sectors = arrayOf("500", "Try Again", "200", "-100", "100", "0", "2")
    private val random = Random()
    private var isSpinning = false
    private var currentChances = 1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentSpinBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Observe coin changes
        viewModel.coins.observe(viewLifecycleOwner) {
            binding.coin.text = it.toString()
        }

        // Navigate to Withdraw screen
        binding.coin.setOnClickListener {
            findNavController().navigate(R.id.action_global_withdrawFragment)
        }

        binding.textView7.text = currentChances.toString()

        binding.Spin.setOnClickListener {
            if (!isSpinning) {
                if (currentChances > 0) {
                    spin()
                } else {
                    Toast.makeText(requireContext(), "No more spin chances!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun spin() {
        isSpinning = true
        currentChances--
        binding.textView7.text = currentChances.toString()

        val degrees = random.nextFloat() * 3600 + 720
        val rotateAnimation = RotateAnimation(
            0f, degrees,
            Animation.RELATIVE_TO_SELF, 0.5f,
            Animation.RELATIVE_TO_SELF, 0.5f
        )

        rotateAnimation.duration = 5000
        rotateAnimation.fillAfter = true
        rotateAnimation.interpolator = DecelerateInterpolator()

        rotateAnimation.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation?) {}

            override fun onAnimationEnd(animation: Animation?) {
                val endAngle = degrees % 360
                val sectorIndex = (endAngle / (360f / sectors.size)).toInt()
                val result = sectors[sectorIndex]

                showResultDialog(result)
                isSpinning = false
            }

            override fun onAnimationRepeat(animation: Animation?) {}
        })

        binding.imageView12.startAnimation(rotateAnimation)
    }

    private fun showResultDialog(result: String) {
        val dialogBuilder = AlertDialog.Builder(requireContext())
        dialogBuilder.setTitle("Spin Result")

        when (result) {
            "Try Again" -> dialogBuilder.setMessage("Better luck next time!")
            "-100" -> dialogBuilder.setMessage("Oh no! You lost 100 coins.")
            "2" -> dialogBuilder.setMessage("Congratulations! You won 2 extra spin chances!")
            else -> dialogBuilder.setMessage("Congratulations! You won $result coins!")
        }

        dialogBuilder.setPositiveButton("Claim") { dialog, _ ->
            when (result) {
                "-100" -> viewModel.updateCoins(-100, "Spin: Loss")
                "2" -> {
                    currentChances += 2
                    binding.textView7.text = currentChances.toString()
                }
                !in arrayOf("Try Again", "0") -> {
                    val coinsWon = result.toIntOrNull() ?: 0
                    viewModel.updateCoins(coinsWon, "Spin: Win")
                }
            }
            dialog.dismiss()
        }

        val resultDialog = dialogBuilder.create()
        resultDialog.show()
    }
}