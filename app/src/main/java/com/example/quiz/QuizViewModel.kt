package com.example.quiz

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class QuizViewModel : ViewModel() {

    private val questions = geographyQuestions

    var currentIndex by mutableStateOf(0)
        private set
    var score by mutableStateOf(0)
        private set
    var selectedAnswer by mutableStateOf<Int?>(null)
        private set
    var finished by mutableStateOf(false)
        private set

    val currentQuestion: Question
        get() = questions[currentIndex]

    val totalQuestions: Int
        get() = questions.size

    fun selectAnswer(index: Int) {
        if (selectedAnswer != null) return
        selectedAnswer = index
        if (index == currentQuestion.correctIndex) {
            score += 10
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

    fun restart() {
        currentIndex = 0
        score = 0
        selectedAnswer = null
        finished = false
    }
}
