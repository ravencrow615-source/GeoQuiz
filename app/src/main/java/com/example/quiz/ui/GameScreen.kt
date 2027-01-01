package com.example.quiz.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.quiz.GameViewModel
import com.example.quiz.R
import kotlinx.coroutines.delay

private val SeaBg = Color(0xFFE8F4F8)
private val CardBg = Color(0xFFFFFFFF)
private val TextDark = Color(0xFF1B3A4B)
private val AccentGold = Color(0xFFF29F05)
private val AccentGoldDark = Color(0xFFC87F00)
private val AccentBlue = Color(0xFF1E88E5)
private val LightBlue = Color(0xFFD6EAF2)
private val CorrectColor = Color(0xFF4CAF50)
private val WrongColor = Color(0xFFE53935)

@Composable
fun GameScreen(
    playerNames: List<String>,
    playerAvatars: List<Int>,
    onExitToMenu: () -> Unit
) {
    val vm: GameViewModel = viewModel()
    val context = LocalContext.current

    LaunchedEffect(playerNames) {
        if (playerNames.isNotEmpty()) {
            vm.startGame(playerNames, playerAvatars)
        }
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

    LaunchedEffect(vm.showAnswerResult) {
        if (vm.showAnswerResult) {
            if (vm.lastAnswerCorrect) Sounds.playCorrect()
            else Sounds.playWrong()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(SeaBg)) {

        if (vm.showMap) {
            GameMapScreen(
                routePoints = vm.routePoints,
                playerPositions = vm.players.map { it.position },
                playerColors = vm.players.map { it.color },
                currentPlayerIndex = vm.currentPlayerIndex,
                moveFrom = vm.moveFrom,
                moveTo = vm.moveTo,
                isMoving = vm.isMoving,
                mapScale = vm.mapZoomScale,
                mapOffset = vm.mapZoomOffset,
                onMoveFinished = { vm.onMoveFinished() }
            )
        }

        if (!vm.showIntro && !vm.finished) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (player != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = player.avatarRes),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(3.dp, Color(player.color), RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "Ходит: ${player.name}",
                            color = TextDark,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            fontFamily = FontFamily.SansSerif
                        )
                    }
                }

                if (!vm.showRollResult && !vm.showQuestion && !vm.isMoving && !vm.showEvent) {
                    Button(
                        onClick = {
                            Sounds.playClick()
                            vm.rollDice()
                        },
                        modifier = Modifier
                            .width(180.dp)
                            .height(64.dp),
                        shape = RoundedCornerShape(4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TextDark,
                            contentColor = AccentGold
                        ),
                        border = BorderStroke(3.dp, AccentGold),
                        elevation = ButtonDefaults.buttonElevation(8.dp)
                    ) {
                        Text(
                            "🎲 Бросить",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif
                        )
                    }
                }

                if (vm.showRollResult) {
                    var dicePhase by remember { mutableStateOf(true) }
                    var spinValue by remember { mutableStateOf((1..6).random()) }

                    val infinite = rememberInfiniteTransition(label = "diceSpin")
                    val wobble by infinite.animateFloat(
                        initialValue = -18f,
                        targetValue = 18f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 120, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "diceWobble"
                    )
                    val jump by infinite.animateFloat(
                        initialValue = -20f,
                        targetValue = 0f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "diceJump"
                    )

                    LaunchedEffect(vm.showRollResult) {
                        if (vm.showRollResult) {
                            dicePhase = true
                            val start = System.currentTimeMillis()
                            while (System.currentTimeMillis() - start < 1000) {
                                spinValue = (1..6).random()
                                delay(70)
                            }
                            spinValue = vm.dice ?: 1
                            dicePhase = false
                            delay(1000)
                            vm.confirmRollResult()
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CardBg,
                        border = BorderStroke(3.dp, TextDark),
                        shadowElevation = 12.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (dicePhase) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        "🎲",
                                        fontSize = 48.sp,
                                        modifier = Modifier
                                            .offset(y = jump.dp)
                                            .graphicsLayer { rotationZ = wobble }
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        "$spinValue",
                                        fontSize = 48.sp,
                                        fontWeight = FontWeight.Black,
                                        color = AccentGold,
                                        fontFamily = FontFamily.Serif
                                    )
                                }
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text("🎲", fontSize = 48.sp)
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        "${vm.dice}",
                                        fontSize = 48.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(player?.color ?: 0xFF4CAF50),
                                        fontFamily = FontFamily.Serif
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                if (vm.showQuestion && q != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardBg),
                        border = BorderStroke(2.dp, TextDark),
                        elevation = CardDefaults.cardElevation(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                q.text,
                                color = AccentGold,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Serif,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${vm.timerLeft} сек",
                                    color = if (vm.timerLeft <= 3) WrongColor else TextDark,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Spacer(Modifier.width(12.dp))
                                LinearProgressIndicator(
                                    progress = { vm.timerLeft / 20f },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp),
                                    color = if (vm.timerLeft <= 3) WrongColor else AccentBlue,
                                    trackColor = LightBlue
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            val letters = listOf("A", "B", "C", "D")
                            q.options.forEachIndexed { i, option ->
                                if (!vm.hiddenOptions.contains(i)) {
                                    val isSelected = vm.lastAnswerIndex == i
                                    val bgColor = when {
                                        isSelected && vm.lastAnswerCorrect -> CorrectColor
                                        isSelected && !vm.lastAnswerCorrect -> WrongColor
                                        else -> CardBg
                                    }
                                    val textColor = if (isSelected) Color.White else TextDark

                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(58.dp)
                                            .padding(vertical = 4.dp)
                                            .clickable(enabled = !vm.showAnswerResult) {
                                                Sounds.playClick()
                                                vm.answer(i)
                                            },
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(2.dp, TextDark),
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
                                                        else LightBlue,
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
                        }
                    }

                    if (player != null && player.hints > 0) {
                        Spacer(Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 80.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                HintButton(
                                    hints = player.hints,
                                    enabled = !vm.showAnswerResult && vm.hiddenOptions.isEmpty(),
                                    onClick = {
                                        Sounds.playClick()
                                        vm.useHint()
                                    }
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "ПОДСКАЗКА 50/50",
                                    color = TextDark.copy(alpha = 0.7f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.SansSerif,
                                    letterSpacing = 2.sp
                                )
                            }
                        }
                    }
                }
            }

            if (vm.showAnswerResult) {
                Dialog(
                    onDismissRequest = { },
                    properties = DialogProperties(
                        dismissOnBackPress = false,
                        dismissOnClickOutside = false
                    )
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CardBg,
                        border = BorderStroke(3.dp, TextDark),
                        shadowElevation = 12.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                        ) {
                            Text(
                                if (vm.lastAnswerCorrect) "✅" else "❌",
                                fontSize = 48.sp
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                vm.answerMessage,
                                fontFamily = FontFamily.Serif,
                                color = TextDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                lineHeight = 28.sp
                            )
                            Spacer(Modifier.height(24.dp))
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                                Button(
                                    onClick = {
                                        Sounds.playClick()
                                        vm.confirmAnswerResult()
                                    },
                                    shape = RoundedCornerShape(4.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = TextDark,
                                        contentColor = AccentGold
                                    ),
                                    border = BorderStroke(2.dp, AccentGold),
                                    elevation = ButtonDefaults.buttonElevation(4.dp)
                                ) {
                                    Text(
                                        "OK",
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.SansSerif,
                                        fontSize = 16.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (vm.showEvent) {
                Dialog(
                    onDismissRequest = { },
                    properties = DialogProperties(
                        dismissOnBackPress = false,
                        dismissOnClickOutside = false
                    )
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CardBg,
                        border = BorderStroke(3.dp, TextDark),
                        shadowElevation = 12.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                        ) {
                            Text(
                                if (vm.eventDelta > 0) "🎁" else "⚠️",
                                fontSize = 48.sp
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                vm.eventText,
                                fontFamily = FontFamily.Serif,
                                color = TextDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                lineHeight = 26.sp
                            )
                            Spacer(Modifier.height(24.dp))
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                                Button(
                                    onClick = {
                                        Sounds.playClick()
                                        vm.dismissEvent()
                                    },
                                    shape = RoundedCornerShape(4.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = TextDark,
                                        contentColor = AccentGold
                                    ),
                                    border = BorderStroke(2.dp, AccentGold),
                                    elevation = ButtonDefaults.buttonElevation(4.dp)
                                ) {
                                    Text(
                                        "OK",
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.SansSerif,
                                        fontSize = 16.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (vm.finished && vm.winner != null) {
            var winVisible by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                winVisible = true
                Sounds.playWin(context)
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center
            ) {
                Fireworks()

                AnimatedVisibility(
                    visible = winVisible,
                    enter = scaleIn(
                        initialScale = 0.3f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    ) + fadeIn(
                        animationSpec = spring(stiffness = Spring.StiffnessLow)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🏆", fontSize = 72.sp)
                        Spacer(Modifier.height(12.dp))

                        PulsingWinnerTitle()

                        Spacer(Modifier.height(8.dp))
                        Text(
                            vm.winner!!.name,
                            color = CardBg,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(24.dp))
                        Text(
                            vm.winnerPhrase,
                            color = CardBg.copy(alpha = 0.9f),
                            fontSize = 18.sp,
                            fontStyle = FontStyle.Italic,
                            textAlign = TextAlign.Center,
                            fontFamily = FontFamily.Cursive
                        )
                        Spacer(Modifier.height(40.dp))
                        Button(
                            onClick = {
                                Sounds.playClick()
                                Sounds.stopWin()
                                vm.resetAll()
                                onExitToMenu()
                            },
                            modifier = Modifier
                                .width(260.dp)
                                .height(64.dp),
                            shape = RoundedCornerShape(4.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TextDark,
                                contentColor = AccentGold
                            ),
                            border = BorderStroke(3.dp, AccentGold),
                            elevation = ButtonDefaults.buttonElevation(8.dp)
                        ) {
                            Text(
                                "В меню",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.SansSerif
                            )
                        }
                    }
                }
            }
        }

        if (vm.showIntro) {
            var introVisible by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) { introVisible = true }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.75f)),
                contentAlignment = Alignment.Center
            ) {
                AnimatedVisibility(
                    visible = introVisible,
                    enter = scaleIn(
                        initialScale = 0.3f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    ) + fadeIn(
                        animationSpec = spring(stiffness = Spring.StiffnessLow)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Путешествие начинается!",
                            color = AccentGold,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Serif,
                            textAlign = TextAlign.Center,
                            lineHeight = 36.sp
                        )
                        Spacer(Modifier.height(24.dp))
                        Text(
                            "Вы стоите на пороге большого приключения.",
                            color = CardBg,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Впереди — 100 шагов пути, которые таят в себе интересные вопросы и неожиданные препятствия.",
                            color = CardBg.copy(alpha = 0.9f),
                            fontSize = 16.sp,
                            fontFamily = FontFamily.Serif,
                            textAlign = TextAlign.Center,
                            lineHeight = 22.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Цель — первым добраться до финиша. Удачи!",
                            color = CardBg.copy(alpha = 0.9f),
                            fontSize = 16.sp,
                            fontFamily = FontFamily.Serif,
                            textAlign = TextAlign.Center,
                            lineHeight = 22.sp
                        )
                        Spacer(Modifier.height(32.dp))
                        Button(
                            onClick = {
                                Sounds.playClick()
                                vm.dismissIntro()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentGold,
                                contentColor = TextDark
                            )
                        ) {
                            Text(
                                "В путь!",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif
                            )
                        }
                    }
                }
            }
        }

        val skip = vm.skipMessage
        if (skip != null && !vm.showIntro && !vm.finished) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            Sounds.playClick()
                            vm.clearSkipMessage()
                        },
                    shape = RoundedCornerShape(4.dp),
                    colors = CardDefaults.cardColors(containerColor = WrongColor),
                    border = BorderStroke(3.dp, TextDark),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            skip,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            fontFamily = FontFamily.SansSerif,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HintButton(
    hints: Int,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "hintPulse")
    val scale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hintScale"
    )

    Box(
        modifier = Modifier
            .width(172.dp)
            .height(50.dp)
            .scale(if (enabled) scale else 1f)
            .background(
                color = if (enabled) Color(0xFFFFF3D6) else Color(0xFFF0F0F0),
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = 2.dp,
                color = if (enabled) AccentGoldDark else TextDark.copy(alpha = 0.4f),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(enabled = enabled) {
                Sounds.playClick()
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text("💡", fontSize = 18.sp)
            Spacer(Modifier.width(6.dp))
            Text(
                "$hints",
                color = TextDark,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                fontFamily = FontFamily.SansSerif
            )
        }
    }
}

@Composable
private fun PulsingWinnerTitle() {
    val infinite = rememberInfiniteTransition(label = "winnerTitle")
    val scale by infinite.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "winnerScale"
    )
    val alpha by infinite.animateFloat(
        initialValue = 0.7f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "winnerAlpha"
    )

    Box(contentAlignment = Alignment.Center) {
        Text(
            "У нас есть победитель!",
            color = AccentGold.copy(alpha = alpha * 0.4f),
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Serif,
            textAlign = TextAlign.Center,
            modifier = Modifier.graphicsLayer {
                scaleX = scale * 1.04f
                scaleY = scale * 1.04f
            }
        )
        Text(
            "У нас есть победитель!",
            color = AccentGold.copy(alpha = alpha),
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Serif,
            textAlign = TextAlign.Center,
            modifier = Modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
        )
    }
}
