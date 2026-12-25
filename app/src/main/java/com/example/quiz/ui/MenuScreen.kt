package com.example.quiz.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quiz.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SeaBg = Color(0xFFE8F4F8)
private val CardBg = Color(0xFFFFFFFF)
private val TextDark = Color(0xFF1B3A4B)
private val AccentGold = Color(0xFFF29F05)
private val AccentGoldDark = Color(0xFFC87F00)
private val AccentBlue = Color(0xFF1E88E5)

@Composable
fun MenuScreen(
    onStart: () -> Unit,
    onHowToPlay: () -> Unit,
    onExit: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SeaBg)
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Логотип",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = slideInHorizontally(
                    initialOffsetX = { -it - 200 },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )
            ) {
                GameButton("НАЧАТЬ ПУТЕШЕСТВИЕ", onStart, TextDark, AccentGold)
            }

            AnimatedVisibility(
                visible = visible,
                enter = slideInHorizontally(
                    initialOffsetX = { it + 200 },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )
            ) {
                GameButton("КАК ИГРАТЬ?", onHowToPlay, AccentGold, AccentGoldDark)
            }

            AnimatedVisibility(
                visible = visible,
                enter = slideInHorizontally(
                    initialOffsetX = { -it - 200 },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )
            ) {
                GameButton("ВЫХОД", onExit, AccentBlue, AccentBlue)
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            "v. 1.18\nravencrow615@gmail.com",
            color = TextDark.copy(alpha = 0.5f),
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun GameButton(
    text: String,
    onClick: () -> Unit,
    color: Color,
    borderColor: Color
) {
    val contentColor = if (color == TextDark) AccentGold else CardBg

    val wave = remember { mutableStateListOf<Float>().apply { repeat(text.length) { add(0f) } } }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        delay(300)
        for (i in text.indices) {
            scope.launch {
                wave[i] = -10f
                delay(100)
                wave[i] = 0f
            }
            delay(20)
        }
    }

    Button(
        onClick = {
            Sounds.playClick()
            onClick()
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        shape = RoundedCornerShape(4.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = contentColor
        ),
        border = BorderStroke(3.dp, borderColor),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
        contentPadding = PaddingValues(horizontal = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            text.forEachIndexed { index, ch ->
                Text(
                    text = ch.toString(),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.SansSerif,
                    color = contentColor,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.graphicsLayer {
                        translationY = wave.getOrElse(index) { 0f }
                    }
                )
            }
        }
    }
}
