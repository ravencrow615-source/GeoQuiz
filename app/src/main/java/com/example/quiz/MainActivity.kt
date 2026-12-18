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
import com.example.quiz.ui.MenuScreen
import com.example.quiz.ui.QuizScreen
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

enum class Screen { MENU, QUIZ, RESULT }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = SandColorScheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    QuizApp(onExit = { finish() })
                }
            }
        }
    }
}

@Composable
fun QuizApp(onExit: () -> Unit) {
    val vm: QuizViewModel = viewModel()
    var screen by remember { mutableStateOf(Screen.MENU) }

    LaunchedEffect(vm.finished) {
        if (vm.finished) screen = Screen.RESULT
    }

    when (screen) {
        Screen.MENU -> MenuScreen(
            onStart = {
                vm.startNewGame()
                screen = Screen.QUIZ
            },
            onExit = onExit
        )

        Screen.QUIZ -> QuizScreen(
            viewModel = vm,
            onFinish = { screen = Screen.RESULT },
            onReturnToMenu = {
                vm.startNewGame()
                screen = Screen.MENU
            }
        )

        Screen.RESULT -> ResultScreen(
            score = vm.score,
            maxScore = vm.totalQuestions * 10,
            bestScore = vm.bestScore,
            onRestart = {
                vm.startNewGame()
                screen = Screen.QUIZ
            },
            onMenu = {
                screen = Screen.MENU
            }
        )
    }
}
