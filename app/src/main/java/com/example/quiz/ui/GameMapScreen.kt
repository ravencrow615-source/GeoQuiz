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
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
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
    val srcWidth = 1280f
    val srcHeight = 1600f

    var animatedPos by remember { mutableStateOf(moveFrom.toFloat()) }
    var showRing by remember { mutableStateOf(false) }
    var ignitedCount by remember { mutableStateOf(0) }
    var showFireColumn by remember { mutableStateOf(false) }

    // Размер экрана (в пикселях)
    var screenSize by remember { mutableStateOf(IntSize.Zero) }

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
        // Карта с Crop — заполняет весь экран
        Image(
            painter = painterResource(id = R.drawable.world_map),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { screenSize = it }
        )

        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val screenW = size.width
            val screenH = size.height

            // Crop: масштаб = max(ширина/высота)
            val scale = maxOf(screenW / srcWidth, screenH / srcHeight)
            val drawW = srcWidth * scale
            val drawH = srcHeight * scale
            val offsetX = (screenW - drawW) / 2f
            val offsetY = (screenH - drawH) / 2f

            // Пересчёт точки карты → пиксели экрана
            fun mapToScreen(p: Offset): Offset =
                Offset(offsetX + p.x * scale, offsetY + p.y * scale)

            val playerColor = Color(playerColors.getOrElse(currentPlayerIndex) { 0xFF4CAF50 })

            // Точки маршрута
            routePoints.forEachIndexed { index, point ->
                val p = mapToScreen(point)
                val radius = if (index == 0 || index == routePoints.size - 1) 24f * scale else 12f * scale
                drawCircle(PointColor, radius, p)
            }

            // Загоревшиеся точки
            if (isMoving && ignitedCount > 0) {
                for (i in 1..ignitedCount) {
                    val idx = moveFrom + i
                    if (idx < routePoints.size) {
                        val p = mapToScreen(routePoints[idx])
                        val isFinal = idx == moveTo
                        val r = if (isFinal) 22f * scale else 14f * scale
                        drawCircle(playerColor, r, p)
                    }
                }
            }

            // Фишки игроков (кроме анимируемой)
            playerPositions.forEachIndexed { idx, pos ->
                if (pos < routePoints.size && (idx != currentPlayerIndex || !isMoving)) {
                    val p = mapToScreen(routePoints[pos])
                    val color = Color(playerColors.getOrElse(idx) { 0xFF4CAF50 })
                    drawCircle(color, 20f * scale, p)
                }
            }

            // Анимируемая фишка + столб огня
            if (isMoving && moveFrom != moveTo) {
                val posIndex = animatedPos.toInt().coerceIn(0, routePoints.size - 1)
                val p = mapToScreen(routePoints[posIndex])
                drawCircle(playerColor, 22f * scale, p)

                if (showFireColumn) {
                    val colH = 80f * scale
                    val colW = 20f * scale
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                playerColor.copy(alpha = 0f),
                                playerColor.copy(alpha = 0.8f)
                            ),
                            startY = p.y - colH,
                            endY = p.y
                        ),
                        topLeft = Offset(p.x - colW / 2f, p.y - colH),
                        size = Size(colW, colH)
                    )
                }
            }

            // Кольцо-цель
            if (showRing && moveTo < routePoints.size) {
                val p = mapToScreen(routePoints[moveTo])
                drawCircle(
                    color = playerColor,
                    radius = 26f * scale,
                    center = p,
                    style = Stroke(width = 5f * scale)
                )
            }
        }
    }
}
