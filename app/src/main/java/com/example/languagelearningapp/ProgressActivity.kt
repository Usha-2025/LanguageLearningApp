package com.example.languagelearningapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.languagelearningapp.data.DataManager
import com.example.languagelearningapp.databinding.ActivityProgressBinding

class ProgressActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProgressBinding
    private var selectedLanguage = "Spanish"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProgressBinding.inflate(layoutInflater)
        setContentView(binding.root)

        selectedLanguage = intent.getStringExtra("language") ?: "Spanish"

        setupClickListeners()
        setupRecyclerView()
        loadProgressData()
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnResetProgress.setOnClickListener {
            showResetConfirmationDialog()
        }
    }

    private fun setupRecyclerView() {
        binding.recyclerViewCategories.layoutManager = LinearLayoutManager(this)
    }

    private fun loadProgressData() {
        val progress = DataManager.getLearningProgress(selectedLanguage)
        val allWords = DataManager.getWordsByLanguage(selectedLanguage)

        updateProgressUI(progress)
        loadCategoryProgress(allWords)
    }

    private fun updateProgressUI(progress: com.example.languagelearningapp.data.LearningProgress) {
        binding.tvWordsLearned.text = "${progress.learnedWords} / ${progress.totalWords}"
        binding.tvAccuracy.text = "${progress.accuracy.toInt()}%"
        binding.tvTotalQuestions.text = progress.totalQuestions.toString()
        binding.tvCorrectAnswers.text = progress.correctAnswers.toString()

        binding.progressBarWords.max = progress.totalWords
        binding.progressBarWords.progress = progress.learnedWords
    }

    private fun loadCategoryProgress(allWords: List<com.example.languagelearningapp.data.WordItem>) {
        val categoryProgress = allWords.groupBy { it.category }.map { (category, words) ->
            CategoryProgress(
                categoryName = category,
                totalWords = words.size,
                learnedWords = words.count { it.isLearned },
                accuracy = if (words.sumOf { it.totalAttempts } > 0) {
                    (words.sumOf { it.correctAnswers } * 100f) / words.sumOf { it.totalAttempts }
                } else 0f
            )
        }

        binding.recyclerViewCategories.adapter = CategoryProgressAdapter(categoryProgress)
    }

    private fun showResetConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Reset Progress")
            .setMessage("Are you sure you want to reset all your learning progress? This action cannot be undone.")
            .setPositiveButton("Reset") { _, _ ->
                resetProgress()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun resetProgress() {
        DataManager.resetProgress()
        loadProgressData()
        Toast.makeText(this, "Progress reset successfully", Toast.LENGTH_SHORT).show()
    }
}

data class CategoryProgress(
    val categoryName: String,
    val totalWords: Int,
    val learnedWords: Int,
    val accuracy: Float
)

class CategoryProgressAdapter(private val categories: List<CategoryProgress>) :
    RecyclerView.Adapter<CategoryProgressAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val categoryName: TextView = view.findViewById(R.id.tvCategoryName)
        val progressText: TextView = view.findViewById(R.id.tvProgressText)
        val accuracyText: TextView = view.findViewById(R.id.tvAccuracyText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_category_progress, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val category = categories[position]
        holder.categoryName.text = category.categoryName
        holder.progressText.text = "${category.learnedWords} / ${category.totalWords} words"
        holder.accuracyText.text = "${category.accuracy.toInt()}% accuracy"
    }

    override fun getItemCount() = categories.size
}