package com.example.quiz.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quiz.R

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
    onHowToPlay: () -> Unit,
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
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(12.dp),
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
                GameButton("НАЧАТЬ ПУТЕШЕСТВИЕ", onStart, Terracotta, TerracottaDark)
            }

            AnimatedVisibility(
                visible = visible,
                enter = slideInHorizontally(
                    initialOffsetX = { it + 200 },
                    animationSpec = tween(durationMillis = 500, delayMillis = 150)
                )
            ) {
                GameButton("КАК ИГРАТЬ?", onHowToPlay, Olive, Color(0xFF4E6B41))
            }

            AnimatedVisibility(
                visible = visible,
                enter = slideInHorizontally(
                    initialOffsetX = { -it - 200 },
                    animationSpec = tween(durationMillis = 500, delayMillis = 300)
                )
            ) {
                GameButton("ВЫХОД", onExit, Color(0xFF7B5E57), Color(0xFF5D4037))
            }
        }

        Spacer(Modifier.height(20.dp))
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
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Serif,
            color = Cream
        )
    }
}
