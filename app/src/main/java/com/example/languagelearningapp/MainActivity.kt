package com.example.languagelearningapp

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.languagelearningapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var selectedLanguage = "Spanish"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupLanguageSpinner()
        setupClickListeners()
    }

    private fun setupLanguageSpinner() {
        val languages = arrayOf("Spanish", "French", "German", "Italian", "Portuguese")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, languages)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerLanguage.adapter = adapter

        binding.spinnerLanguage.setOnItemSelectedListener(object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                selectedLanguage = languages[position]
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        })
    }

    private fun setupClickListeners() {
        binding.cardVocabulary.setOnClickListener {
            val intent = Intent(this, VocabularyActivity::class.java)
            intent.putExtra("language", selectedLanguage)
            startActivity(intent)
        }

        binding.cardQuiz.setOnClickListener {
            val intent = Intent(this, QuizActivity::class.java)
            intent.putExtra("language", selectedLanguage)
            startActivity(intent)
        }

        binding.cardProgress.setOnClickListener {
            val intent = Intent(this, ProgressActivity::class.java)
            intent.putExtra("language", selectedLanguage)
            startActivity(intent)
        }
    }
}