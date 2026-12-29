package com.example.quiz

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import com.example.quiz.ui.routeEvents
import com.example.quiz.ui.testRoutePoints

data class PlayerState(
    val name: String,
    val avatarRes: Int,
    val color: Long,
    var position: Int = 0,
    var hints: Int = 1,
    var skipNextTurn: Boolean = false
)

class GameViewModel : ViewModel() {

    val players = mutableStateListOf<PlayerState>()
    val routePoints: List<Offset> = testRoutePoints

    var currentPlayerIndex by mutableStateOf(0)
        private set
    var dice by mutableStateOf<Int?>(null)
        private set
    var currentQuestion by mutableStateOf<Question?>(null)
        private set
    var currentCell by mutableStateOf(0)
        private set
    var showQuestion by mutableStateOf(false)
        private set
    var timerLeft by mutableStateOf(15)
        private set
    var finished by mutableStateOf(false)
        private set
    var winner by mutableStateOf<PlayerState?>(null)
        private set
    var winnerPhrase by mutableStateOf("")
        private set
    var hiddenOptions by mutableStateOf<List<Int>>(emptyList())
        private set

    var showRollResult by mutableStateOf(false)
        private set
    var showAnswerResult by mutableStateOf(false)
        private set
    var lastAnswerCorrect by mutableStateOf(false)
        private set
    var lastAnswerIndex by mutableStateOf<Int?>(null)
        private set
    var answerMessage by mutableStateOf("")
        private set

    var skipMessage by mutableStateOf<String?>(null)
        private set

    var showIntro by mutableStateOf(true)
        private set

    // Карта
    var showMap by mutableStateOf(false)
        private set
    var mapZoomScale by mutableStateOf(1f)
        private set
    var mapZoomOffset by mutableStateOf(Offset.Zero)
        private set
    var isMoving by mutableStateOf(false)
        private set
    var moveFrom by mutableStateOf(0)
        private set
    var moveTo by mutableStateOf(0)
        private set

    // События
    var showEvent by mutableStateOf(false)
        private set
    var eventText by mutableStateOf("")
        private set
    var eventDelta by mutableStateOf(0)
        private set

    val totalCells: Int
        get() = routePoints.size

    private val wrongMessages = listOf(
        "Садись! 2!",
        "В принципе ничего удивительного.",
        "9 классов коридорного образования дают о себе знать.",
        "Ты серьёзно?"
    )

    private val winnerPhrases = listOf(
        "Да ты читер!",
        "Идеально! Или просто случайность?",
        "Только давай в следующий раз не гуглить",
        "Молодец, 4. Потому что на 5 даже я не знаю",
        "Мне страшно за будущее географии",
        "Но Боромир сделал бы это быстрее",
        "Сомнительно, но окей"
    )

    fun startGame(playerNames: List<String>, playerAvatars: List<Int>) {
        players.clear()
        val colors = listOf(
            0xFF4CAF50,
            0xFF2196F3,
            0xFFFFC107,
            0xFF9C27B0
        ).shuffled()
        playerNames.forEachIndexed { i, name ->
            players.add(PlayerState(
                name = name,
                avatarRes = playerAvatars.getOrElse(i) { R.drawable.avatar1 },
                color = colors[i]
            ))
        }
        currentPlayerIndex = 0
        dice = null
        currentQuestion = null
        currentCell = 0
        showQuestion = false
        finished = false
        winner = null
        winnerPhrase = ""
        timerLeft = 15
        hiddenOptions = emptyList()
        showRollResult = false
        showAnswerResult = false
        lastAnswerCorrect = false
        lastAnswerIndex = null
        answerMessage = ""
        skipMessage = null
        showIntro = true
        showMap = true
        mapZoomScale = 1f
        mapZoomOffset = Offset.Zero
        isMoving = false
        moveFrom = 0
        moveTo = 0
        showEvent = false
        eventText = ""
        eventDelta = 0
    }

    fun resetAll() {
        players.clear()
        currentPlayerIndex = 0
        dice = null
        currentQuestion = null
        currentCell = 0
        showQuestion = false
        finished = false
        winner = null
        winnerPhrase = ""
        timerLeft = 15
        hiddenOptions = emptyList()
        showRollResult = false
        showAnswerResult = false
        lastAnswerCorrect = false
        lastAnswerIndex = null
        answerMessage = ""
        skipMessage = null
        showIntro = true
        showMap = true
        mapZoomScale = 1f
        mapZoomOffset = Offset.Zero
        isMoving = false
        moveFrom = 0
        moveTo = 0
        showEvent = false
        eventText = ""
        eventDelta = 0
    }

    fun dismissIntro() { showIntro = false }

    fun rollDice() {
        if (showQuestion || finished || isMoving || showRollResult) return
        val roll = (1..6).random()
        dice = roll
        showRollResult = true
    }

    fun confirmRollResult() {
        showRollResult = false
        val roll = dice ?: return
        val player = players[currentPlayerIndex]
        val oldPos = player.position
        val newPos = (oldPos + roll).coerceAtMost(totalCells - 1)

        player.position = newPos
        currentCell = newPos

        isMoving = true
        moveFrom = oldPos
        moveTo = newPos
    }

    fun onMoveFinished() {
        if (isMoving) {
            isMoving = false

            if (currentCell >= totalCells - 1) {
                finished = true
                winner = players[currentPlayerIndex]
                winnerPhrase = winnerPhrases.random()
                return
            }

            val ev = routeEvents[currentCell]
            if (ev != null) {
                eventText = ev.text
                eventDelta = ev.hintDelta
                showEvent = true
                return
            }

            askQuestion()
        }
    }

    fun dismissEvent() {
        showEvent = false
        val player = players[currentPlayerIndex]
        player.hints = (player.hints + eventDelta).coerceAtLeast(0)
        eventText = ""
        eventDelta = 0
        askQuestion()
    }

    private fun askQuestion() {
        val country = geographyQuestions.getOrNull(currentCell)?.country ?: ""
        val base = geographyQuestions.random()
        val indexed = base.options.mapIndexed { idx, opt -> idx to opt }.shuffled()
        val newCorrect = indexed.indexOfFirst { it.first == base.correctIndex }
        val shuffledQuestion = base.copy(
            country = country,
            options = indexed.map { it.second },
            correctIndex = newCorrect
        )
        currentQuestion = shuffledQuestion
        showQuestion = true
        timerLeft = 15
        hiddenOptions = emptyList()
    }

    fun useHint() {
        val q = currentQuestion ?: return
        val player = players[currentPlayerIndex]
        if (player.hints <= 0 || hiddenOptions.isNotEmpty()) return
        player.hints -= 1
        hiddenOptions = q.options.indices
            .filter { it != q.correctIndex }
            .shuffled()
            .take(2)
    }

    fun answer(index: Int) {
        val q = currentQuestion ?: return
        if (showAnswerResult) return
        val player = players[currentPlayerIndex]

        lastAnswerCorrect = index == q.correctIndex
        lastAnswerIndex = index
        answerMessage = if (lastAnswerCorrect) "Молодец! Это правильный ответ!" else wrongMessages.random()

        if (!lastAnswerCorrect) {
            player.skipNextTurn = true
        }

        showAnswerResult = true
    }

    fun confirmAnswerResult() {
        showAnswerResult = false
        lastAnswerIndex = null
        nextTurn()
    }

    fun timeout() {
        if (showAnswerResult) return
        val player = players[currentPlayerIndex]
        lastAnswerCorrect = false
        lastAnswerIndex = null
        answerMessage = wrongMessages.random()
        player.skipNextTurn = true
        showAnswerResult = true
    }

    fun resetTimer() { timerLeft = 15 }

    fun tickTimer() { if (timerLeft > 0) timerLeft -= 1 }

    private fun nextTurn() {
        showQuestion = false
        showRollResult = false
        currentQuestion = null
        dice = null
        hiddenOptions = emptyList()
        timerLeft = 15
        showEvent = false
        eventText = ""
        eventDelta = 0

        if (players.isEmpty()) return
        var next = (currentPlayerIndex + 1) % players.size
        var guard = 0
        val skippedNames = mutableListOf<String>()

        while (players[next].skipNextTurn && guard < players.size) {
            players[next].skipNextTurn = false
            skippedNames.add(players[next].name)
            next = (next + 1) % players.size
            guard++
        }

        currentPlayerIndex = next
        skipMessage = if (skippedNames.isNotEmpty()) {
            when (skippedNames.size) {
                1 -> "${skippedNames[0]} пропускает ход"
                else -> skippedNames.joinToString(", ") + " пропускают ход"
            }
        } else null
    }

    fun clearSkipMessage() { skipMessage = null }

    fun restart() {
        startGame(players.map { it.name }, players.map { it.avatarRes })
    }
}
