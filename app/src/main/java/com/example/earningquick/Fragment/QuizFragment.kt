package com.example.earningquick.Fragment

import android.os.Bundle
import android.os.CountDownTimer
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.earningquick.R
import com.example.earningquick.databinding.FragmentQuizBinding
import com.example.earningquick.model.Question
import com.example.earningquick.viewmodel.MainViewModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class QuizFragment : Fragment() {

    private val binding: FragmentQuizBinding by lazy {
        FragmentQuizBinding.inflate(layoutInflater)
    }
    private val viewModel: MainViewModel by activityViewModels()

    private lateinit var questions: List<Question>
    private var currentQuestionIndex = 0
    private var score = 0
    private var timer: CountDownTimer? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val category = requireArguments().getString("category")
        loadQuestions(category)
        displayQuestion()
        startTimer()

        binding.nextButton.setOnClickListener {
            val selectedOptionId = binding.optionsGroup.checkedRadioButtonId
            if (selectedOptionId != -1) {
                val selectedOption = view.findViewById<RadioButton>(selectedOptionId).text.toString()
                if (selectedOption == questions[currentQuestionIndex].correctAnswer) {
                    score++
                }
                currentQuestionIndex++
                if (currentQuestionIndex < questions.size) {
                    displayQuestion()
                } else {
                    // Quiz finished
                    showResults()
                }
            } else {
                Toast.makeText(requireContext(), "Please select an option", Toast.LENGTH_SHORT).show()
            }
        }

        binding.finishButton.setOnClickListener {
            showResults()
        }

        binding.backToHomeButton.setOnClickListener {
            findNavController().navigate(R.id.action_home)
        }
    }

    private fun startTimer() {
        timer = object : CountDownTimer(30000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = millisUntilFinished / 1000
                binding.timerText.text = String.format("00:%02d", seconds)
            }

            override fun onFinish() {
                showResults()
            }
        }.start()
    }

    private fun loadQuestions(category: String?) {
        try {
            val inputStream = requireContext().assets.open("categories.json")
            val json = inputStream.bufferedReader().use { it.readText() }
            val type = object : TypeToken<Map<String, List<Question>>>() {}.type
            val questionsMap: Map<String, List<Question>> = Gson().fromJson(json, type)
            questions = questionsMap[category] ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Error loading questions", Toast.LENGTH_SHORT).show()
        }
    }

    private fun displayQuestion() {
        val question = questions[currentQuestionIndex]
        binding.questionText.text = question.question
        binding.option1.text = question.option1
        binding.option2.text = question.option2
        binding.option3.text = question.option3
        binding.option4.text = question.option4
        binding.optionsGroup.clearCheck()
    }

    private fun showResults() {
        timer?.cancel()
        binding.quizLayout.visibility = View.GONE
        binding.resultsLayout.visibility = View.VISIBLE
        binding.resultText.text = "You scored $score out of ${questions.size}"
        viewModel.updateCoins(score * 10, "Quiz Reward")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        timer?.cancel()
    }
}
