package com.example.quiz.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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

private val SandBg = Color(0xFFF4E9D0)
private val Paper = Color(0xFFFAF3E3)
private val DarkBrown = Color(0xFF3E2723)
private val Terracotta = Color(0xFFC97B4A)
private val TerracottaDark = Color(0xFFA85E33)
private val Cream = Color(0xFFFFF8E7)

@Composable
fun PlayersScreen(
    onBack: () -> Unit,
    onStartGame: (Int) -> Unit
) {
    var count by remember { mutableStateOf(2) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SandBg)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Сколько игроков?",
            color = DarkBrown,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(32.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            for (n in 1..4) {
                val selected = count == n
                Button(
                    onClick = { count = n },
                    modifier = Modifier.size(64.dp),
                    shape = RoundedCornerShape(32.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selected) Terracotta else Paper,
                        contentColor = if (selected) Cream else DarkBrown
                    ),
                    border = BorderStroke(2.dp, if (selected) TerracottaDark else DarkBrown.copy(alpha = 0.3f)),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("$n", fontSize = 22.sp, fontWeight = FontWeight.Black)
                }
            }
        }

        Spacer(Modifier.height(48.dp))

        Button(
            onClick = { onStartGame(count) },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Terracotta,
                contentColor = Cream
            ),
            border = BorderStroke(2.dp, TerracottaDark)
        ) {
            Text(
                "НАЧАТЬ",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Serif
            )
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
