package com.example.quiz

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class QuizViewModel : ViewModel() {

    private var questions: List<ActiveQuestion> = emptyList()

    var currentIndex by mutableStateOf(0)
        private set
    var score by mutableStateOf(0)
        private set
    var selectedAnswer by mutableStateOf<Int?>(null)
        private set
    var finished by mutableStateOf(false)
        private set
    var failed by mutableStateOf(false)
        private set
    var bestScore by mutableStateOf(0)

    val currentQuestion: ActiveQuestion
        get() = questions[currentIndex]

    val totalQuestions: Int
        get() = questions.size

    fun startNewGame() {
        questions = geographyQuestions.shuffled().map { it.shuffled() }
        currentIndex = 0
        score = 0
        selectedAnswer = null
        finished = false
        failed = false
    }

    fun selectAnswer(index: Int) {
        if (selectedAnswer != null) return
        selectedAnswer = index
        if (index == currentQuestion.correctIndex) {
            score += 10
        } else {
            failed = true
        }
    }

    fun nextQuestion() {
        if (currentIndex + 1 < questions.size) {
            currentIndex++
            selectedAnswer = null
        } else {
            finished = true
        }
    }

    fun restart() = startNewGame()

    fun updateBest(newBest: Int) {
        if (newBest > bestScore) bestScore = newBest
    }
}
