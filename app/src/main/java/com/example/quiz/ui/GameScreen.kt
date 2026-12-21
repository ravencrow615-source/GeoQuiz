package com.example.quiz.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.quiz.GameViewModel
import com.example.quiz.geographyQuestions
import kotlinx.coroutines.delay

private val SandBg = Color(0xFFF4E9D0)
private val Paper = Color(0xFFFAF3E3)
private val DarkBrown = Color(0xFF3E2723)
private val Terracotta = Color(0xFFC97B4A)
private val TerracottaDark = Color(0xFFA85E33)
private val Cream = Color(0xFFFFF8E7)
private val CorrectColor = Color(0xFF4CAF50)
private val WrongColor = Color(0xFFE53935)

@Composable
fun GameScreen(
    playerNames: List<String>,
    onExitToMenu: () -> Unit
) {
    val vm: GameViewModel = viewModel()
    LaunchedEffect(playerNames) {
        if (vm.players.isEmpty() && playerNames.isNotEmpty()) vm.startGame(playerNames)
    }

    val player = vm.players.getOrNull(vm.currentPlayerIndex)
    val q = vm.currentQuestion

    if (vm.showQuestion && !vm.showAnswerResult) {
        LaunchedEffect(vm.currentQuestion) {
            vm.resetTimer()
            while (vm.timerLeft > 0) {
                delay(1000)
                vm.tickTimer()
            }
            if (vm.timerLeft == 0) vm.timeout()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(SandBg)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ── Верхняя плашка игрока ─────────────────────────────
            if (player != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(Color(player.color), CircleShape)
                                .border(2.dp, DarkBrown, CircleShape)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Ходит: ${player.name}",
                            color = DarkBrown,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            fontFamily = FontFamily.SansSerif
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("💡", fontSize = 18.sp)
                        Text(
                            " ${player.hints}",
                            color = DarkBrown,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            // ── Плашка пропуска хода ──────────────────────────────
            val skip = vm.skipMessage
            if (skip != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Terracotta)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            skip,
                            color = Cream,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            fontFamily = FontFamily.SansSerif,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { vm.clearSkipMessage() }) {
                            Text("OK", color = Cream, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // ── Экран вопроса ─────────────────────────────────────
            if (vm.showQuestion && q != null) {
                Text(
                    "Клетка ${vm.currentCell}: ${q.country}",
                    color = Terracotta,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Serif,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    q.text,
                    color = DarkBrown,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                // Таймер: число + полоса
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${vm.timerLeft} сек",
                        color = if (vm.timerLeft <= 3) WrongColor else DarkBrown,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(Modifier.width(12.dp))
                    LinearProgressIndicator(
                        progress = { vm.timerLeft / 15f },
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp),
                        color = if (vm.timerLeft <= 3) WrongColor else Terracotta,
                        trackColor = Paper
                    )
                }

                Spacer(Modifier.height(8.dp))

                // Варианты ответа с буквами A–D
                val letters = listOf("A", "B", "C", "D")
                q.options.forEachIndexed { i, option ->
                    if (!vm.hiddenOptions.contains(i)) {
                        val isSelected = vm.lastAnswerIndex == i
                        val bgColor = when {
                            isSelected && vm.lastAnswerCorrect -> CorrectColor
                            isSelected && !vm.lastAnswerCorrect -> WrongColor
                            else -> Paper
                        }
                        val textColor = if (isSelected) Color.White else DarkBrown

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp)
                                .clickable(enabled = !vm.showAnswerResult) { vm.answer(i) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(2.dp, DarkBrown),
                            colors = CardDefaults.cardColors(containerColor = bgColor)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(
                                            if (isSelected) Color.White.copy(alpha = 0.25f)
                                            else Terracotta.copy(alpha = 0.15f),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        letters[i],
                                        color = textColor,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 16.sp,
                                        fontFamily = FontFamily.SansSerif
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    option,
                                    color = textColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    fontFamily = FontFamily.SansSerif
                                )
                            }
                        }
                    }
                }

                // Подсказка 50/50
                if (player != null && player.hints > 0 && !vm.showAnswerResult) {
                    OutlinedButton(
                        onClick = { vm.useHint() },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = DarkBrown.copy(alpha = 0.7f)
                        )
                    ) {
                        Text(
                            "💡 50/50",
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 15.sp
                        )
                    }
                }

            // ── Экран победителя ──────────────────────────────────
            } else if (vm.finished && vm.winner != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🏆", fontSize = 72.sp)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "У нас есть победитель!",
                        color = Terracotta,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Serif,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        vm.winner!!.name,
                        color = DarkBrown,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(24.dp))
                    Text(
                        "«${vm.winnerPhrase}»",
                        color = DarkBrown.copy(alpha = 0.85f),
                        fontSize = 18.sp,
                        fontStyle = FontStyle.Italic,
                        textAlign = TextAlign.Center,
                        fontFamily = FontFamily.Cursive
                    )
                    Spacer(Modifier.height(40.dp))
                    Button(
                        onClick = onExitToMenu,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Terracotta)
                    ) {
                        Text(
                            "В меню",
                            color = Cream,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif
                        )
                    }
                }

            // ── Ожидание броска ───────────────────────────────────
            } else {
                Spacer(Modifier.weight(1f))
                Text(
                    "🎲 Брось кубик!",
                    color = DarkBrown,
                    fontSize = 24.sp,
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
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.SansSerif
                    )
                }
                Spacer(Modifier.weight(1f))
            }
        }

        // ── Окно результата броска ───────────────────────────────
        if (vm.showRollResult && q != null) {
            var spinning by remember { mutableStateOf(true) }
            var spinCountry by remember { mutableStateOf(geographyQuestions.first().country) }

            LaunchedEffect(vm.showRollResult) {
                if (vm.showRollResult) {
                    spinning = true
                    val startTime = System.currentTimeMillis()
                    val duration = 2000L
                    while (System.currentTimeMillis() - startTime < duration) {
                        spinCountry = geographyQuestions.random().country
                        delay(60)
                    }
                    spinning = false
                }
            }

            AlertDialog(
                onDismissRequest = { },
                title = {
                    Text(
                        "🎲 На кубике выпало ${vm.dice}",
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        color = DarkBrown
                    )
                },
                text = {
                    Column {
                        Text(
                            if (spinning) "Клетка ${vm.currentCell}: $spinCountry"
                            else "Клетка ${vm.currentCell}: ${q.country}",
                            fontFamily = FontFamily.Serif,
                            color = DarkBrown,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Spacer(Modifier.height(10.dp))
                        if (!spinning) {
                            Text(
                                "Внимание! Вопрос!",
                                fontFamily = FontFamily.Serif,
                                color = Terracotta,
                                fontWeight = FontWeight.Black,
                                fontSize = 17.sp
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = { vm.confirmRollResult() },
                        enabled = !spinning
                    ) {
                        Text("OK", fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = Paper
            )
        }

        // ── Окно результата ответа ───────────────────────────────
        if (vm.showAnswerResult) {
            AlertDialog(
                onDismissRequest = { },
                title = {
                    Text(
                        if (vm.lastAnswerCorrect) "✅ Верно!" else "❌ Ошибка",
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = DarkBrown
                    )
                },
                text = {
                    Text(
                        vm.answerMessage,
                        fontFamily = FontFamily.Serif,
                        color = DarkBrown,
                        fontSize = 16.sp
                    )
                },
                confirmButton = {
                    TextButton(onClick = { vm.confirmAnswerResult() }) {
                        Text("OK", fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = Paper
            )
        }
    }
}
