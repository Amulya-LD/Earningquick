package com.example.earningquick

import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.earningquick.databinding.ActivityQuizBinding
import com.example.earningquick.model.HistoryModel
import com.example.earningquick.model.QuestionModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class QuizActivity : AppCompatActivity(), View.OnClickListener {

    private lateinit var binding: ActivityQuizBinding
    private var questionModel: List<QuestionModel> = listOf()
    private var currentQuestionIndex = 0
    private var score = 0
    private var timer: CountDownTimer? = null
    private var selectedAnswer = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuizBinding.inflate(layoutInflater)
        setContentView(binding.root)

        questionModel = intent.getParcelableArrayListExtra<QuestionModel>("questions") ?: emptyList()

        if (questionModel.isEmpty()) {
            finish()
            return
        }

        binding.apply {
            btn0.setOnClickListener(this@QuizActivity)
            btn1.setOnClickListener(this@QuizActivity)
            btn2.setOnClickListener(this@QuizActivity)
            btn3.setOnClickListener(this@QuizActivity)
            btnnext.setOnClickListener(this@QuizActivity)
        }

        loadQuestions()
        startTimer()
    }

    private fun startTimer() {
        val totalTimeInMillis = (intent.getLongExtra("categoryTime", 0L) * 1000)
        timer = object : CountDownTimer(totalTimeInMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = millisUntilFinished / 1000
                val minutes = seconds / 60
                val remainingSeconds = seconds % 60
                binding.timer.text = String.format("%02d:%02d", minutes, remainingSeconds)
            }

            override fun onFinish() {
                finishQuiz()
            }
        }.start()
    }

    private fun loadQuestions() {
        selectedAnswer = ""
        if (currentQuestionIndex == questionModel.size) {
            finishQuiz()
            return
        }

        binding.apply {
            questionIndicatorTextview.text = "Question ${currentQuestionIndex + 1}/${questionModel.size}"
            quizProgressBar.progress = ((currentQuestionIndex.toFloat() / questionModel.size.toFloat()) * 100).toInt()
            questionTextview.text = questionModel[currentQuestionIndex].question
            btn0.text = questionModel[currentQuestionIndex].options[0]
            btn1.text = questionModel[currentQuestionIndex].options[1]
            btn2.text = questionModel[currentQuestionIndex].options[2]
            btn3.text = questionModel[currentQuestionIndex].options[3]
            // Reset button states
            listOf(btn0, btn1, btn2, btn3).forEach {
                it.setBackgroundColor(Color.WHITE)
                it.isEnabled = true
            }
        }
    }

    private fun finishQuiz() {
        timer?.cancel()
        val coinsWon = score * 10

        if (coinsWon > 0) {
            val user = FirebaseAuth.getInstance().currentUser
            if (user != null) {
                val db = Firebase.firestore
                val userDoc = db.collection("users").document(user.uid)
                userDoc.update("coins", FieldValue.increment(coinsWon.toLong()))

                val historyCollection = userDoc.collection("history")
                val historyItem = HistoryModel(
                    title = "Quiz Reward",
                    timestamp = SimpleDateFormat("dd/MM/yyyy, HH:mm:ss", Locale.getDefault()).format(Date()),
                    amount = coinsWon.toString(),
                    isCredit = true
                )
                historyCollection.add(historyItem)
            }
        }

        val message = "Quiz Finished!\nCorrect Answers: $score\nIncorrect Answers: ${questionModel.size - score}\nCoins Earned: $coinsWon"

        AlertDialog.Builder(this)
            .setTitle("Quiz Finished")
            .setMessage(message)
            .setPositiveButton("OK") { _, _ ->
                finish()
            }
            .setCancelable(false)
            .show()
    }

    private fun checkAnswer() {
        if (selectedAnswer == questionModel[currentQuestionIndex].answer) {
            score++
        }
    }

    override fun onClick(v: View?) {
        val clickedButton = v as? Button

        when (v?.id) {
            R.id.btnnext -> {
                if (selectedAnswer.isNotEmpty()) {
                    checkAnswer()
                    currentQuestionIndex++
                    loadQuestions()
                }
            }
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3 -> {
                selectedAnswer = clickedButton?.text.toString()
                binding.apply {
                    listOf(btn0, btn1, btn2, btn3).forEach {
                        it.isEnabled = false
                        it.setBackgroundColor(Color.WHITE)
                    }
                    clickedButton?.setBackgroundColor(Color.LTGRAY)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
    }
}