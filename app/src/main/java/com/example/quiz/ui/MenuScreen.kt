package com.example.quiz.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val SandBg = Color(0xFFF4E9D0)
private val TopPanel = Color(0xFFE8D5B0)
private val Paper = Color(0xFFFAF3E3)
private val DarkBrown = Color(0xFF3E2723)
private val Terracotta = Color(0xFFC97B4A)
private val TerracottaDark = Color(0xFFA85E33)
private val Olive = Color(0xFF6D8B5B)
private val Cream = Color(0xFFFFF8E7)

@Composable
fun MenuScreen(
    onStart: () -> Unit,
    onExit: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SandBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(TopPanel)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(Paper, RoundedCornerShape(28.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("🧭", fontSize = 30.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "ИГРОК",
                    color = DarkBrown,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Serif
                )
                Text(
                    "Гео-викторина",
                    color = DarkBrown.copy(alpha = 0.7f),
                    fontSize = 13.sp
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🎓", fontSize = 20.sp)
                Text("100%", color = DarkBrown, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🏆", fontSize = 20.sp)
                Text("5", color = DarkBrown, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Paper, SandBg)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Terracotta, Olive, Color.Transparent)
                        ),
                        RoundedCornerShape(120.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "ГЕО\nВИКТОРИНА",
                    color = Cream,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Serif,
                    textAlign = TextAlign.Center,
                    lineHeight = 42.sp
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = slideInHorizontally(
                    initialOffsetX = { -it - 200 },
                    animationSpec = tween(durationMillis = 500)
                )
            ) {
                GameButton("БЫСТРАЯ ИГРА", onStart, Terracotta, TerracottaDark)
            }

            AnimatedVisibility(
                visible = visible,
                enter = slideInHorizontally(
                    initialOffsetX = { it + 200 },
                    animationSpec = tween(durationMillis = 500, delayMillis = 150)
                )
            ) {
                GameButton("ВЫХОД", onExit, Olive, Color(0xFF4E6B41))
            }
        }

        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(TopPanel)
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            BottomIcon("🏅", "РЕЙТИНГ")
            BottomIcon("🎖️", "НАГРАДЫ")
            BottomIcon("💎", "СТАТУС")
            BottomIcon("ℹ️", "ПОМОЩЬ")
            BottomIcon("⚙️", "НАСТРОЙКИ")
        }
    }
}

@Composable
private fun GameButton(
    text: String,
    onClick: () -> Unit,
    color: Color,
    borderColor: Color
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = Cream
        ),
        border = BorderStroke(2.dp, borderColor),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
    ) {
        Text(
            text,
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Serif,
            color = Cream
        )
    }
}

@Composable
private fun BottomIcon(emoji: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, fontSize = 26.sp)
        Text(
            label,
            color = DarkBrown.copy(alpha = 0.8f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
