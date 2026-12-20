package com.example.quiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.quiz.ui.HowToPlayScreen
import com.example.quiz.ui.MenuScreen
import com.example.quiz.ui.PlayersScreen
import com.example.quiz.ui.GameScreen
import com.example.quiz.ui.ResultScreen

private val SandColorScheme = lightColorScheme(
    primary = Color(0xFF5D4037),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF8D6E63),
    background = Color(0xFFF4E9D0),
    onBackground = Color(0xFF1E1E1E),
    surface = Color(0xFFFAF3E3),
    onSurface = Color(0xFF1E1E1E),
    surfaceVariant = Color(0xFFEFE0C4),
    onSurfaceVariant = Color(0xFF1E1E1E)
)

enum class Screen { MENU, HOW_TO_PLAY, PLAYERS, GAME, RESULT }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = SandColorScheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNav(onExit = { finish() })
                }
            }
        }
    }
}

@Composable
fun AppNav(onExit: () -> Unit) {
    val vm: QuizViewModel = viewModel()
    var screen by remember { mutableStateOf(Screen.MENU) }
    var playerCount by remember { mutableStateOf(2) }

    when (screen) {
        Screen.MENU -> MenuScreen(
            onStart = { screen = Screen.PLAYERS },
            onHowToPlay = { screen = Screen.HOW_TO_PLAY },
            onExit = onExit
        )

        Screen.HOW_TO_PLAY -> HowToPlayScreen(
            onBack = { screen = Screen.MENU }
        )

        Screen.PLAYERS -> PlayersScreen(
            onBack = { screen = Screen.MENU },
            onStartGame = { count ->
                playerCount = count
                vm.startNewGame()
                screen = Screen.GAME
            }
        )

        Screen.GAME -> GameScreen(
            playerCount = playerCount,
            onExitToMenu = { screen = Screen.MENU }
        )

        Screen.RESULT -> ResultScreen(
            score = vm.score,
            maxScore = vm.totalQuestions * 10,
            bestScore = vm.bestScore,
            onRestart = {
                vm.startNewGame()
                screen = Screen.GAME
            },
            onMenu = { screen = Screen.MENU }
        )
    }
}
