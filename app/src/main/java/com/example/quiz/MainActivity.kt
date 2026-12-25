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
import androidx.compose.ui.platform.LocalContext
import com.example.quiz.ui.GameScreen
import com.example.quiz.ui.HowToPlayScreen
import com.example.quiz.ui.MenuScreen
import com.example.quiz.ui.PlayersScreen
import com.example.quiz.ui.Sounds

private val SeaColorScheme = lightColorScheme(
    primary = Color(0xFFF29F05),
    onPrimary = Color(0xFF1B3A4B),
    secondary = Color(0xFF1E88E5),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFE8F4F8),
    onBackground = Color(0xFF1B3A4B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1B3A4B),
    surfaceVariant = Color(0xFFD6EAF2),
    onSurfaceVariant = Color(0xFF1B3A4B)
)

enum class Screen { MENU, HOW_TO_PLAY, PLAYERS, GAME }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Sounds.init(applicationContext)

        setContent {
            MaterialTheme(colorScheme = SeaColorScheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNav(onExit = { finish() })
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        Sounds.pauseMusic()
        Sounds.stopWin()
    }

    override fun onResume() {
        super.onResume()
        Sounds.resumeMusic()
    }
}

@Composable
fun AppNav(onExit: () -> Unit) {
    val context = LocalContext.current
    var screen by remember { mutableStateOf(Screen.MENU) }
    var playerNames by remember { mutableStateOf(listOf<String>()) }
    var playerAvatars by remember { mutableStateOf(listOf<Int>()) }

    LaunchedEffect(Unit) {
        Sounds.startMusic(context)
    }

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
            onStartGame = { names, avatars ->
                playerNames = names
                playerAvatars = avatars
                screen = Screen.GAME
            }
        )

        Screen.GAME -> GameScreen(
            playerNames = playerNames,
            playerAvatars = playerAvatars,
            onExitToMenu = { screen = Screen.MENU }
        )
    }
}
