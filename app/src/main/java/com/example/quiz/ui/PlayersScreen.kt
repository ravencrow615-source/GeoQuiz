package com.example.quiz.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quiz.R

private val SeaBg = Color(0xFFE8F4F8)
private val CardBg = Color(0xFFFFFFFF)
private val TextDark = Color(0xFF1B3A4B)
private val AccentGold = Color(0xFFF29F05)
private val AccentGoldDark = Color(0xFFC87F00)
private val AccentBlue = Color(0xFF1E88E5)
private val LightBlue = Color(0xFFD6EAF2)

@Composable
fun PlayersScreen(
    onBack: () -> Unit,
    onStartGame: (List<String>, List<Int>) -> Unit
) {
    var count by remember { mutableStateOf(2) }
    val names = remember { mutableStateListOf("", "", "", "") }
    val avatars = remember { mutableStateListOf(R.drawable.avatar1, R.drawable.avatar2, R.drawable.avatar3, R.drawable.avatar4) }

    val avatarList = listOf(
        R.drawable.avatar1,
        R.drawable.avatar2,
        R.drawable.avatar3,
        R.drawable.avatar4,
        R.drawable.avatar5,
        R.drawable.avatar6,
        R.drawable.avatar7,
        R.drawable.avatar8,
        R.drawable.avatar9,
        R.drawable.avatar10
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SeaBg)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Сколько игроков?",
            color = TextDark,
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
                    onClick = {
                        Sounds.playClick()
                        count = n
                    },
                    modifier = Modifier.size(60.dp),
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selected) TextDark else CardBg,
                        contentColor = if (selected) AccentGold else TextDark
                    ),
                    border = BorderStroke(2.dp, if (selected) AccentGold else TextDark.copy(alpha = 0.3f)),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("$n", fontSize = 20.sp, fontWeight = FontWeight.Black)
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            "Введите имена игроков:",
            color = TextDark,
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
                    focusedBorderColor = AccentGold,
                    unfocusedBorderColor = TextDark.copy(alpha = 0.4f),
                    focusedLabelColor = AccentGold,
                    unfocusedLabelColor = TextDark.copy(alpha = 0.6f),
                    focusedTextColor = TextDark,
                    unfocusedTextColor = TextDark
                )
            )

            Spacer(Modifier.height(6.dp))
            Text(
                "Аватарка игрока ${i + 1}:",
                color = TextDark.copy(alpha = 0.7f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))

            avatarList.chunked(5).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { resId ->
                        val selected = avatars[i] == resId
                        Image(
                            painter = painterResource(id = resId),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .background(CardBg, RoundedCornerShape(10.dp))
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) AccentGold else TextDark.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    Sounds.playClick()
                                    avatars[i] = resId
                                }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
            }

            Spacer(Modifier.height(10.dp))
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                Sounds.playClick()
                val nameList = (0 until count).map { i ->
                    names[i].ifBlank { "Игрок ${i + 1}" }
                }
                val avatarIds = (0 until count).map { i -> avatars[i] }
                onStartGame(nameList, avatarIds)
            },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            shape = RoundedCornerShape(4.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = TextDark,
                contentColor = AccentGold
            ),
            border = BorderStroke(3.dp, AccentGold)
        ) {
            Text(
                "НАЧАТЬ",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.SansSerif
            )
        }

        Spacer(Modifier.height(16.dp))

        OutlinedButton(
            onClick = {
                Sounds.playClick()
                onBack()
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(2.dp, TextDark.copy(alpha = 0.5f))
        ) {
            Text("← Назад", fontSize = 16.sp, color = TextDark)
        }
    }
}
