package com.example.quiz.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.quiz.R
import kotlinx.coroutines.delay

private val MapBg = Color(0xFFE8F4F8)
private val PointColor = Color(0xFFE53935)

@Composable
fun GameMapScreen(
    routePoints: List<Offset>,
    playerPositions: List<Int>,
    playerColors: List<Long>,
    currentPlayerIndex: Int,
    moveFrom: Int,
    moveTo: Int,
    isMoving: Boolean,
    mapScale: Float,
    mapOffset: Offset,
    onMoveFinished: () -> Unit
) {
    val srcWidth = 3648f
    val srcHeight = 4544f

    var animatedPos by remember { mutableStateOf(moveFrom.toFloat()) }
    var showRing by remember { mutableStateOf(false) }
    var ignitedCount by remember { mutableStateOf(0) }
    var showFireColumn by remember { mutableStateOf(false) }

    LaunchedEffect(moveFrom, moveTo, isMoving) {
        if (isMoving && moveTo > moveFrom) {
            animatedPos = moveFrom.toFloat()
            showRing = true
            ignitedCount = 0
            delay(300)

            val stepCount = moveTo - moveFrom
            for (i in 1..stepCount) {
                animatedPos = moveFrom + i.toFloat()
                ignitedCount = i
                showFireColumn = true
                delay(150)
                showFireColumn = false
                delay(50)
            }
            showRing = false
            onMoveFinished()
        } else if (!isMoving) {
            animatedPos = playerPositions.getOrElse(currentPlayerIndex) { 0 }.toFloat()
            showRing = false
            ignitedCount = 0
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MapBg),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.world_map),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val playerColor = Color(playerColors.getOrElse(currentPlayerIndex) { 0xFF4CAF50 })

            // Точки маршрута
            routePoints.forEachIndexed { index, point ->
                val px = point.x / srcWidth * size.width
                val py = point.y / srcHeight * size.height
                val radius = if (index == 0 || index == routePoints.size - 1) 24f else 12f
                drawCircle(PointColor, radius, Offset(px, py))
            }

            // Загоревшиеся точки (от moveFrom до moveFrom + ignitedCount)
            if (isMoving && ignitedCount > 0) {
                for (i in 1..ignitedCount) {
                    val idx = moveFrom + i
                    if (idx < routePoints.size) {
                        val point = routePoints[idx]
                        val px = point.x / srcWidth * size.width
                        val py = point.y / srcHeight * size.height
                        val isFinal = idx == moveTo
                        val r = if (isFinal) 22f else 14f
                        drawCircle(playerColor, r, Offset(px, py))
                    }
                }
            }

            // Фишки игроков (кроме анимируемой)
            playerPositions.forEachIndexed { idx, pos ->
                if (pos < routePoints.size && (idx != currentPlayerIndex || !isMoving)) {
                    val point = routePoints[pos]
                    val px = point.x / srcWidth * size.width
                    val py = point.y / srcHeight * size.height
                    val color = Color(playerColors.getOrElse(idx) { 0xFF4CAF50 })
                    drawCircle(color, 20f, Offset(px, py))
                }
            }

            // Анимируемая фишка
            if (isMoving && moveFrom != moveTo) {
                val posIndex = animatedPos.toInt().coerceIn(0, routePoints.size - 1)
                val point = routePoints[posIndex]
                val px = point.x / srcWidth * size.width
                val py = point.y / srcHeight * size.height
                drawCircle(playerColor, 22f, Offset(px, py))

                // Столб огня над текущей точкой
                if (showFireColumn) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                playerColor.copy(alpha = 0f),
                                playerColor.copy(alpha = 0.8f)
                            ),
                            startY = py - 80f,
                            endY = py
                        ),
                        topLeft = Offset(px - 10f, py - 80f),
                        size = Size(20f, 80f)
                    )
                }
            }

            // Кольцо-цель
            if (showRing && moveTo < routePoints.size) {
                val target = routePoints[moveTo]
                val tx = target.x / srcWidth * size.width
                val ty = target.y / srcHeight * size.height
                drawCircle(
                    color = playerColor,
                    radius = 26f,
                    center = Offset(tx, ty),
                    style = Stroke(width = 5f)
                )
            }
        }
    }
}
