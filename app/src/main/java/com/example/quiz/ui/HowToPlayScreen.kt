package com.example.quiz.ui

import androidx.compose.foundation.BorderStroke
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

private val SeaBg = Color(0xFFE8F4F8)
private val CardBg = Color(0xFFFFFFFF)
private val TextDark = Color(0xFF1B3A4B)
private val AccentGold = Color(0xFFF29F05)
private val AccentBlue = Color(0xFF1E88E5)
private val LightBlue = Color(0xFFD6EAF2)

@Composable
fun HowToPlayScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SeaBg)
            .padding(24.dp)
    ) {
        Text(
            "КАК ИГРАТЬ?",
            color = TextDark,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(Modifier.height(20.dp))

        Card(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(3.dp, TextDark),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                HowStep("🎲", "Бросай кубик", "Ход игрока — кубик от 1 до 6. Твоя фишка движется вперёд по странам мира.")
                HowStep("🌍", "Отвечай на вопрос", "На каждой клетке — вопрос о стране. На ответ даётся 15 секунд.")
                HowStep("✅", "Правильный ответ", "Ход переходит следующему игроку.")
                HowStep("❌", "Неправильный ответ", "Ты пропускаешь следующий ход.")
                HowStep("💡", "Подсказка", "У каждого игрока есть 1 подсказка 50/50. Кнопка в правом верхнем углу.")
                HowStep("🏆", "Победа", "Побеждает тот, кто первым дойдёт до 195-й клетки.")
            }
        }

        Spacer(Modifier.height(16.dp))

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(2.dp, TextDark.copy(alpha = 0.5f))
        ) {
            Text("← Назад", fontSize = 16.sp, color = TextDark)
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
                color = TextDark,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                fontFamily = FontFamily.Serif
            )
            Text(
                text,
                color = TextDark.copy(alpha = 0.8f),
                fontSize = 14.sp
            )
        }
    }
}
