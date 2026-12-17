package com.example.quiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.quiz.ui.MenuScreen
import com.example.quiz.ui.QuizScreen
import com.example.quiz.ui.ResultScreen

private val SpaceColorScheme = darkColorScheme(
    primary          = Color(0xFF4FC3F7),
    onPrimary        = Color(0xFF003544),
    secondary        = Color(0xFF81D4FA),
    onSecondary      = Color(0xFF003544),
    background       = Color(0xFF0D1B2A),
    onBackground     = Color(0xFFE0E0E0),
    surface          = Color(0xFF1B263B),
    onSurface        = Color(0xFFE0E0E0),
    surfaceVariant   = Color(0xFF25324A),
    onSurfaceVariant = Color(0xFFE0E0E0)
)

enum class Screen { MENU, QUIZ, RESULT }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = SpaceColorScheme) {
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
                vm.restart()
                screen = Screen.QUIZ
            },
            onExit = onExit
        )

        Screen.QUIZ -> QuizScreen(
            viewModel = vm,
            onFinish = { screen = Screen.RESULT }
        )

        Screen.RESULT -> ResultScreen(
            score = vm.score,
            maxScore = vm.totalQuestions * 10,
            onRestart = {
                vm.restart()
                screen = Screen.QUIZ
            },
            onMenu = {
                vm.restart()
                screen = Screen.MENU
            }
        )
    }
}
