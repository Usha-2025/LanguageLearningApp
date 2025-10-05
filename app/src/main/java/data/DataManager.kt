package com.example.languagelearningapp.data

data class WordItem(
    val id: Int,
    val englishWord: String,
    val translatedWord: String,
    val language: String,
    val category: String,
    val pronunciation: String = "",
    val difficulty: Int = 1,
    var isLearned: Boolean = false,
    var correctAnswers: Int = 0,
    var totalAttempts: Int = 0
)

data class QuizQuestion(
    val word: WordItem,
    val options: List<String>,
    val correctAnswer: String
)

data class LearningProgress(
    val totalWords: Int,
    val learnedWords: Int,
    val correctAnswers: Int,
    val totalQuestions: Int,
    val accuracy: Float
)

object DataManager {
    private val spanishWords = listOf(
        WordItem(1, "Hello", "Hola", "Spanish", "Greetings", "OH-lah"),
        WordItem(2, "Good morning", "Buenos días", "Spanish", "Greetings", "BWAY-nohs DEE-ahs"),
        WordItem(3, "Thank you", "Gracias", "Spanish", "Greetings", "GRAH-see-ahs"),
        WordItem(4, "Goodbye", "Adiós", "Spanish", "Greetings", "ah-DYOHS"),
        WordItem(5, "Please", "Por favor", "Spanish", "Greetings", "por fah-VOR"),
        WordItem(6, "Water", "Agua", "Spanish", "Food & Drink", "AH-gwah"),
        WordItem(7, "Food", "Comida", "Spanish", "Food & Drink", "koh-MEE-dah"),
        WordItem(8, "Coffee", "Café", "Spanish", "Food & Drink", "kah-FEH"),
        WordItem(9, "Bread", "Pan", "Spanish", "Food & Drink", "pahn"),
        WordItem(10, "Milk", "Leche", "Spanish", "Food & Drink", "LEH-cheh"),
        WordItem(11, "House", "Casa", "Spanish", "Home", "KAH-sah"),
        WordItem(12, "Family", "Familia", "Spanish", "Home", "fah-MEE-lee-ah"),
        WordItem(13, "Door", "Puerta", "Spanish", "Home", "PWEHR-tah"),
        WordItem(14, "Window", "Ventana", "Spanish", "Home", "behn-TAH-nah"),
        WordItem(15, "Book", "Libro", "Spanish", "Education", "LEE-broh"),
        WordItem(16, "School", "Escuela", "Spanish", "Education", "eh-SKWAY-lah"),
        WordItem(17, "Teacher", "Profesor", "Spanish", "Education", "proh-feh-SOR"),
        WordItem(18, "Student", "Estudiante", "Spanish", "Education", "eh-stoo-DYAHN-teh"),
        WordItem(19, "Friend", "Amigo", "Spanish", "Relationships", "ah-MEE-goh"),
        WordItem(20, "Love", "Amor", "Spanish", "Relationships", "ah-MOR")
    )

    private val allWords = spanishWords.toMutableList()

    fun getWordsByLanguage(language: String): List<WordItem> {
        return allWords.filter { it.language == language }
    }

    fun getWordsByCategory(category: String): List<WordItem> {
        return if (category == "All") allWords else allWords.filter { it.category == category }
    }

    fun getWordsByLanguageAndCategory(language: String, category: String): List<WordItem> {
        return allWords.filter {
            it.language == language && (category == "All" || it.category == category)
        }
    }

    fun updateWord(word: WordItem) {
        val index = allWords.indexOfFirst { it.id == word.id }
        if (index != -1) {
            allWords[index] = word
        }
    }

    fun getRandomWords(count: Int): List<WordItem> {
        return allWords.shuffled().take(count)
    }

    fun resetProgress() {
        allWords.forEachIndexed { index, word ->
            allWords[index] = word.copy(
                isLearned = false,
                correctAnswers = 0,
                totalAttempts = 0
            )
        }
    }

    fun getLearningProgress(language: String): LearningProgress {
        val languageWords = getWordsByLanguage(language)
        val learnedWords = languageWords.count { it.isLearned }
        val totalQuestions = languageWords.sumOf { it.totalAttempts }
        val correctAnswers = languageWords.sumOf { it.correctAnswers }
        val accuracy = if (totalQuestions > 0) (correctAnswers * 100f) / totalQuestions else 0f

        return LearningProgress(
            totalWords = languageWords.size,
            learnedWords = learnedWords,
            correctAnswers = correctAnswers,
            totalQuestions = totalQuestions,
            accuracy = accuracy
        )
    }
}