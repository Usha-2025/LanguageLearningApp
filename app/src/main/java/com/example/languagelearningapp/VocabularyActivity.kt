package com.example.languagelearningapp

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.languagelearningapp.data.DataManager
import com.example.languagelearningapp.data.WordItem
import com.example.languagelearningapp.databinding.ActivityVocabularyBinding

class VocabularyActivity : AppCompatActivity() {
    private lateinit var binding: ActivityVocabularyBinding
    private var currentWords = listOf<WordItem>()
    private var currentWordIndex = 0
    private var isTranslationVisible = false
    private var selectedLanguage = "Spanish"
    private var selectedCategory = "All"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVocabularyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        selectedLanguage = intent.getStringExtra("language") ?: "Spanish"

        setupCategorySpinner()
        setupClickListeners()
        loadWords()
    }

    private fun setupCategorySpinner() {
        val categories = arrayOf("All", "Greetings", "Food & Drink", "Home", "Education", "Relationships")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = adapter

        binding.spinnerCategory.setOnItemSelectedListener(object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                selectedCategory = categories[position]
                loadWords()
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        })
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { finish() }

        binding.flashcardContainer.setOnClickListener {
            toggleTranslationVisibility()
        }

        binding.btnDontKnow.setOnClickListener {
            markWordAsUnknown()
            nextWord()
        }

        binding.btnKnowIt.setOnClickListener {
            markWordAsKnown()
            nextWord()
        }

        binding.btnPrevious.setOnClickListener { previousWord() }
        binding.btnNext.setOnClickListener { nextWord() }
    }

    private fun loadWords() {
        currentWords = DataManager.getWordsByLanguageAndCategory(selectedLanguage, selectedCategory)

        if (currentWords.isNotEmpty()) {
            currentWordIndex = 0
            displayCurrentWord()
        } else {
            Toast.makeText(this, "No words found for $selectedLanguage", Toast.LENGTH_LONG).show()
        }
    }

    private fun displayCurrentWord() {
        if (currentWords.isEmpty()) return

        val currentWord = currentWords[currentWordIndex]
        binding.tvWord.text = currentWord.englishWord
        binding.tvTranslation.text = currentWord.translatedWord
        binding.tvPronunciation.text = "[${currentWord.pronunciation}]"

        hideTranslation()

        binding.btnPrevious.isEnabled = currentWordIndex > 0
        binding.btnNext.isEnabled = currentWordIndex < currentWords.size - 1
    }

    private fun toggleTranslationVisibility() {
        if (isTranslationVisible) {
            hideTranslation()
        } else {
            showTranslation()
        }
    }

    private fun showTranslation() {
        binding.tvTranslation.visibility = View.VISIBLE
        binding.tvPronunciation.visibility = View.VISIBLE
        binding.tvInstruction.text = "Tap to hide translation"
        isTranslationVisible = true
    }

    private fun hideTranslation() {
        binding.tvTranslation.visibility = View.INVISIBLE
        binding.tvPronunciation.visibility = View.INVISIBLE
        binding.tvInstruction.text = "Tap to reveal translation"
        isTranslationVisible = false
    }

    private fun markWordAsKnown() {
        if (currentWords.isEmpty()) return

        val currentWord = currentWords[currentWordIndex].copy(
            isLearned = true,
            correctAnswers = currentWords[currentWordIndex].correctAnswers + 1,
            totalAttempts = currentWords[currentWordIndex].totalAttempts + 1
        )

        DataManager.updateWord(currentWord)
        currentWords = currentWords.toMutableList().apply {
            set(currentWordIndex, currentWord)
        }

        Toast.makeText(this, "Great! Word marked as learned", Toast.LENGTH_SHORT).show()
    }

    private fun markWordAsUnknown() {
        if (currentWords.isEmpty()) return

        val currentWord = currentWords[currentWordIndex].copy(
            isLearned = false,
            totalAttempts = currentWords[currentWordIndex].totalAttempts + 1
        )

        DataManager.updateWord(currentWord)
        currentWords = currentWords.toMutableList().apply {
            set(currentWordIndex, currentWord)
        }

        Toast.makeText(this, "Keep practicing this word!", Toast.LENGTH_SHORT).show()
    }

    private fun nextWord() {
        if (currentWordIndex < currentWords.size - 1) {
            currentWordIndex++
            displayCurrentWord()
        } else {
            Toast.makeText(this, "You've reached the end! Great job!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun previousWord() {
        if (currentWordIndex > 0) {
            currentWordIndex--
            displayCurrentWord()
        }
    }
}