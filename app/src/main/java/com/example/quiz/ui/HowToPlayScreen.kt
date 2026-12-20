package com.example.quiz.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val SandBg = Color(0xFFF4E9D0)
private val Paper = Color(0xFFFAF3E3)
private val DarkBrown = Color(0xFF3E2723)

@Composable
fun HowToPlayScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SandBg)
            .padding(24.dp)
    ) {
        Text(
            "КАК ИГРАТЬ?",
            color = DarkBrown,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(Modifier.height(20.dp))

        Card(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Paper)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                HowStep("🎲", "Бросай кубик", "Ход игрока — кубик от 1 до 6. Твоя фишка движется вперёд по странам мира.")
                HowStep("🌍", "Отвечай на вопрос", "На каждой клетке — вопрос о стране. На ответ даётся 10 секунд.")
                HowStep("✅", "Правильный ответ", "Ход переходит следующему игроку.")
                HowStep("❌", "Неправильный ответ", "Ты пропускаешь ход.")
                HowStep("💡", "Подсказка", "У каждого игрока есть 1 подсказка 50/50. Её можно найти или потерять на некоторых клетках.")
                HowStep("🏆", "Победа", "Побеждает тот, кто первым дойдёт до 195-й клетки. Если кубик выбросил больше — это тоже финиш.")
            }
        }

        Spacer(Modifier.height(16.dp))

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("← Назад", fontSize = 16.sp)
        }
    }
}

@Composable
private fun HowStep(emoji: String, title: String, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(emoji, fontSize = 26.sp)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                title,
                color = DarkBrown,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                fontFamily = FontFamily.Serif
            )
            Text(
                text,
                color = DarkBrown.copy(alpha = 0.8f),
                fontSize = 14.sp
            )
        }
    }
}
