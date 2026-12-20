package com.example.quiz.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.quiz.GameViewModel
import kotlinx.coroutines.delay

private val SandBg = Color(0xFFF4E9D0)
private val Paper = Color(0xFFFAF3E3)
private val DarkBrown = Color(0xFF3E2723)
private val Terracotta = Color(0xFFC97B4A)
private val TerracottaDark = Color(0xFFA85E33)
private val Cream = Color(0xFFFFF8E7)
private val WrongColor = Color(0xFFE53935)

@Composable
fun GameScreen(
    playerCount: Int,
    onExitToMenu: () -> Unit
) {
    val vm: GameViewModel = viewModel()
    LaunchedEffect(playerCount) {
        if (vm.players.isEmpty()) vm.startGame(playerCount)
    }

    val player = vm.players.getOrNull(vm.currentPlayerIndex)
    val q = vm.currentQuestion

    // Таймер на 10 секунд
    if (vm.showQuestion) {
        LaunchedEffect(vm.currentQuestion) {
            vm.timerLeft = 10
            while (vm.timerLeft > 0) {
                delay(1000)
                vm.timerLeft -= 1
            }
            if (vm.timerLeft == 0) vm.timeout()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SandBg)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Верхняя строка: игрок + подсказки
        if (player != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Ходит: ${player.name}",
                    color = DarkBrown,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Serif
                )
                Row {
                    Text("💡", fontSize = 18.sp)
                    Text(" ${player.hints}", color = DarkBrown, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Если показываем вопрос
        if (vm.showQuestion && q != null) {
            Text(
                "Клетка ${vm.currentCell}: ${q.country}",
                color = Terracotta,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Serif
            )
            Text(
                "Вопрос: ${q.text}",
                color = DarkBrown,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )
            Text(
                "⏱ ${vm.timerLeft} сек",
                color = if (vm.timerLeft <= 3) WrongColor else DarkBrown,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            // Варианты ответа
            q.options.forEachIndexed { i, option ->
                if (!vm.hiddenOptions.contains(i)) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clickable {
                                vm.answer(i)
                            },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(2.dp, DarkBrown),
                        colors = CardDefaults.cardColors(containerColor = Paper)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                option,
                                color = DarkBrown,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }

            // Подсказка 50/50
            if (player != null && player.hints > 0) {
                OutlinedButton(
                    onClick = { vm.useHint() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("💡 50/50")
                }
            }

        } else if (vm.finished && vm.winner != null) {
            // Победа
            Text(
                "🏆 Победил ${vm.winner!!.name}!",
                color = Terracotta,
                fontSize = 30.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Serif,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onExitToMenu,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Terracotta)
            ) {
                Text("В меню", color = Cream, fontWeight = FontWeight.Bold)
            }

        } else {
            // Ожидание броска
            Text(
                "🎲 Брось кубик!",
                color = DarkBrown,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { vm.rollDice() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                border = BorderStroke(2.dp, TerracottaDark)
            ) {
                Text(
                    "🎲 Бросить кубик",
                    color = Cream,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}
