package com.example.languagelearningapp

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.languagelearningapp.data.DataManager
import com.example.languagelearningapp.data.QuizQuestion
import com.example.languagelearningapp.data.WordItem
import com.example.languagelearningapp.databinding.ActivityQuizBinding

class QuizActivity : AppCompatActivity() {
    private lateinit var binding: ActivityQuizBinding
    private var quizQuestions = listOf<QuizQuestion>()
    private var currentQuestionIndex = 0
    private var score = 0
    private var selectedLanguage = "Spanish"
    private val totalQuestions = 10

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuizBinding.inflate(layoutInflater)
        setContentView(binding.root)

        selectedLanguage = intent.getStringExtra("language") ?: "Spanish"

        setupClickListeners()
        generateQuiz()
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnOption1.setOnClickListener { selectAnswer(binding.btnOption1) }
        binding.btnOption2.setOnClickListener { selectAnswer(binding.btnOption2) }
        binding.btnOption3.setOnClickListener { selectAnswer(binding.btnOption3) }
        binding.btnOption4.setOnClickListener { selectAnswer(binding.btnOption4) }
    }

    private fun generateQuiz() {
        val allWords = DataManager.getWordsByLanguage(selectedLanguage)

        if (allWords.size < 4) {
            Toast.makeText(this, "Need at least 4 words to generate quiz", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        val shuffledWords = allWords.shuffled()
        val questionsToGenerate = minOf(totalQuestions, shuffledWords.size)

        quizQuestions = shuffledWords.take(questionsToGenerate).map { word ->
            createQuizQuestion(word, allWords)
        }

        binding.progressBar.max = quizQuestions.size
        displayCurrentQuestion()
    }

    private fun createQuizQuestion(correctWord: WordItem, allWords: List<WordItem>): QuizQuestion {
        val wrongWords = allWords.filter { it.id != correctWord.id }.shuffled().take(3)
        val allOptions = (wrongWords + correctWord).map { it.translatedWord }.shuffled()

        return QuizQuestion(
            word = correctWord,
            options = allOptions,
            correctAnswer = correctWord.translatedWord
        )
    }

    private fun displayCurrentQuestion() {
        if (quizQuestions.isEmpty() || currentQuestionIndex >= quizQuestions.size) return

        val question = quizQuestions[currentQuestionIndex]

        binding.tvQuestionNumber.text = "Question ${currentQuestionIndex + 1} of ${quizQuestions.size}"
        binding.progressBar.progress = currentQuestionIndex + 1
        binding.tvQuestion.text = question.word.englishWord
        binding.tvScore.text = "$score/${quizQuestions.size}"

        val buttons = listOf(binding.btnOption1, binding.btnOption2, binding.btnOption3, binding.btnOption4)
        buttons.forEachIndexed { index, button ->
            if (index < question.options.size) {
                button.text = question.options[index]
                button.visibility = View.VISIBLE
                button.isEnabled = true
                resetButtonColor(button)
            } else {
                button.visibility = View.GONE
            }
        }
    }

    private fun selectAnswer(selectedButton: Button) {
        val question = quizQuestions[currentQuestionIndex]
        val selectedAnswer = selectedButton.text.toString()
        val isCorrect = selectedAnswer == question.correctAnswer

        val buttons = listOf(binding.btnOption1, binding.btnOption2, binding.btnOption3, binding.btnOption4)
        buttons.forEach { it.isEnabled = false }

        val updatedWord = question.word.copy(
            correctAnswers = if (isCorrect) question.word.correctAnswers + 1 else question.word.correctAnswers,
            totalAttempts = question.word.totalAttempts + 1,
            isLearned = if (isCorrect && question.word.correctAnswers + 1 >= 3) true else question.word.isLearned
        )
        DataManager.updateWord(updatedWord)

        if (isCorrect) {
            score++
            selectedButton.setBackgroundColor(ContextCompat.getColor(this, R.color.correct_answer))
            Toast.makeText(this, "Correct! 🎉", Toast.LENGTH_SHORT).show()
        } else {
            selectedButton.setBackgroundColor(ContextCompat.getColor(this, R.color.wrong_answer))
            buttons.forEach { button ->
                if (button.text == question.correctAnswer) {
                    button.setBackgroundColor(ContextCompat.getColor(this, R.color.correct_answer))
                }
            }
            Toast.makeText(this, "Incorrect. Correct answer: ${question.correctAnswer}", Toast.LENGTH_LONG).show()
        }

        binding.tvScore.text = "$score/${quizQuestions.size}"

        Handler(Looper.getMainLooper()).postDelayed({
            nextQuestion()
        }, 2000)
    }

    private fun nextQuestion() {
        currentQuestionIndex++

        if (currentQuestionIndex >= quizQuestions.size) {
            showQuizResults()
        } else {
            displayCurrentQuestion()
        }
    }

    private fun showQuizResults() {
        val percentage = (score * 100) / quizQuestions.size
        val message = when {
            percentage >= 90 -> "Excellent! 🌟 You got $score out of ${quizQuestions.size} correct!"
            percentage >= 70 -> "Great job! 👏 You got $score out of ${quizQuestions.size} correct!"
            percentage >= 50 -> "Good effort! 👍 You got $score out of ${quizQuestions.size} correct!"
            else -> "Keep practicing! 💪 You got $score out of ${quizQuestions.size} correct!"
        }

        AlertDialog.Builder(this)
            .setTitle("Quiz Complete!")
            .setMessage(message)
            .setPositiveButton("Try Again") { _, _ ->
                currentQuestionIndex = 0
                score = 0
                generateQuiz()
            }
            .setNegativeButton("Back to Main") { _, _ ->
                finish()
            }
            .setCancelable(false)
            .show()
    }

    private fun resetButtonColor(button: Button) {
        button.setBackgroundColor(ContextCompat.getColor(this, R.color.neutral_answer))
    }
}