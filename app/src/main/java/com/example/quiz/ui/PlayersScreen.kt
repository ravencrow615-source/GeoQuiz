package com.example.quiz.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
    onStartGame: (List<String>) -> Unit
) {
    var count by remember { mutableStateOf(2) }
    val names = remember { mutableStateListOf("", "", "", "") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SandBg)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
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

        Spacer(Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            for (n in 1..4) {
                val selected = count == n
                Button(
                    onClick = { count = n },
                    modifier = Modifier.size(60.dp),
                    shape = RoundedCornerShape(30.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selected) Terracotta else Paper,
                        contentColor = if (selected) Cream else DarkBrown
                    ),
                    border = BorderStroke(2.dp, if (selected) TerracottaDark else DarkBrown.copy(alpha = 0.3f)),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("$n", fontSize = 20.sp, fontWeight = FontWeight.Black)
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            "Введите имена игроков:",
            color = DarkBrown,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif
        )

        Spacer(Modifier.height(12.dp))

        for (i in 0 until count) {
            OutlinedTextField(
                value = names[i],
                onValueChange = { names[i] = it },
                label = { Text("Игрок ${i + 1}") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Terracotta,
                    unfocusedBorderColor = DarkBrown.copy(alpha = 0.4f),
                    focusedLabelColor = Terracotta,
                    unfocusedLabelColor = DarkBrown.copy(alpha = 0.6f),
                    focusedTextColor = DarkBrown,
                    unfocusedTextColor = DarkBrown
                )
            )
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                val list = (0 until count).map { i ->
                    names[i].ifBlank { "Игрок ${i + 1}" }
                }
                onStartGame(list)
            },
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
