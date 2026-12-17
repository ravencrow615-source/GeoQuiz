package com.example.quiz.ui

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BorderColor = Color(0xFF3E2723)

@Composable
fun ResultScreen(
    score: Int,
    maxScore: Int,
    bestScore: Int,
    onRestart: () -> Unit,
    onMenu: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("geo_quiz", Context.MODE_PRIVATE) }

    LaunchedEffect(score) {
        val saved = prefs.getInt("best", 0)
        if (score > saved) prefs.edit().putInt("best", score).apply()
    }

    val best = maxOf(bestScore, prefs.getInt("best", 0))

    val percentage = if (maxScore > 0) score * 100 / maxScore else 0
    val (emoji, title) = when {
        percentage >= 90 -> "🏆" to "Гений географии!"
        percentage >= 70 -> "🌟" to "Отличный результат!"
        percentage >= 50 -> "👍" to "Неплохо!"
        else -> "🚀" to "Есть куда расти"
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(emoji, fontSize = 64.sp)
        Spacer(Modifier.height(16.dp))

        Text(
            text = title,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(24.dp))

        Card(
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(2.dp, BorderColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 48.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Твой счёт", fontSize = 14.sp, color = Color.Black.copy(alpha = 0.7f))
                Spacer(Modifier.height(4.dp))
                Text(
                    "$score",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = MaterialTheme.colorScheme.primary
                )
                Text("из $maxScore", fontSize = 16.sp, color = Color.Black.copy(alpha = 0.7f))
                Spacer(Modifier.height(12.dp))
                Text(
                    "🏆 Рекорд: $best",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = Color.Black
                )
            }
        }

        Spacer(Modifier.height(48.dp))

        Button(
            onClick = onRestart,
            modifier = Modifier.fillMaxWidth().height(58.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("🔄  Играть снова", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = onMenu,
            modifier = Modifier.fillMaxWidth().height(58.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("🏠  В меню", fontSize = 17.sp)
        }
    }
}
