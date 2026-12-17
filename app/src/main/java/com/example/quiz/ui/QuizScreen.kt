package com.example.quiz.ui

import androidx.compose.foundation.BorderStroke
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
import com.example.quiz.QuizViewModel

private val BorderColor = Color(0xFF3E2723)
private val CorrectColor = Color(0xFF4CAF50)
private val WrongColor = Color(0xFFE53935)

@Composable
fun QuizScreen(
    viewModel: QuizViewModel,
    onFinish: () -> Unit
) {
    val q = viewModel.currentQuestion
    val selected = viewModel.selectedAnswer

    if (viewModel.failed) {
        AlertDialog(
            onDismissRequest = { },
            title = {
                Text(
                    "Садись, два!",
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = Color.Black
                )
            },
            text = {
                Text(
                    "Игра начинается сначала.",
                    fontFamily = FontFamily.Serif,
                    color = Color.Black
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.startNewGame() }
                ) {
                    Text(
                        "Заново",
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Вопрос ${viewModel.currentIndex + 1}/${viewModel.totalQuestions}",
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Счёт: ${viewModel.score}",
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = MaterialTheme.colorScheme.primary
            )
        }

        LinearProgressIndicator(
            progress = { (viewModel.currentIndex + 1f) / viewModel.totalQuestions },
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surface
        )

        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 140.dp),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(2.dp, BorderColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = q.text,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    textAlign = TextAlign.Center,
                    lineHeight = 28.sp,
                    color = Color.Black
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        q.options.forEachIndexed { i, option ->
            val isCorrect = i == q.correctIndex
            val isSelected = i == selected
            val bgColor = when {
                selected == null -> MaterialTheme.colorScheme.surface
                isCorrect -> CorrectColor
                isSelected -> WrongColor
                else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
            }
            val textColor = when {
                selected == null -> Color.Black
                isCorrect || isSelected -> Color.White
                else -> Color.Black.copy(alpha = 0.4f)
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .clickable(enabled = selected == null) { viewModel.selectAnswer(i) },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(2.dp, BorderColor),
                colors = CardDefaults.cardColors(containerColor = bgColor)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = option,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = textColor,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }

        Spacer(Modifier.weight(1f))

        if (selected != null && !viewModel.failed) {
            val isLast = viewModel.currentIndex == viewModel.totalQuestions - 1
            Button(
                onClick = { if (isLast) onFinish() else viewModel.nextQuestion() },
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = if (isLast) "Показать результат →" else "Следующий вопрос →",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )
            }
        }
    }
}
