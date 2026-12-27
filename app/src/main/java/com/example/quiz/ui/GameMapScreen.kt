package com.example.quiz.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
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

    var scale by remember { mutableStateOf(mapScale) }
    var offset by remember { mutableStateOf(mapOffset) }

    var animatedPos by remember { mutableStateOf(moveFrom.toFloat()) }

    LaunchedEffect(moveFrom, moveTo, isMoving) {
        if (isMoving && moveTo > moveFrom) {
            animatedPos = moveFrom.toFloat()
            val stepCount = moveTo - moveFrom
            for (i in 1..stepCount) {
                animatedPos = moveFrom + i.toFloat()
                delay(150)
            }
            onMoveFinished()
        } else {
            animatedPos = playerPositions.getOrElse(currentPlayerIndex) { 0 }.toFloat()
        }
    }

    // Зум по области от current-2 до current+8
    LaunchedEffect(moveTo, isMoving) {
        if (!isMoving && routePoints.isNotEmpty()) {
            val from = (moveTo - 2).coerceAtLeast(0)
            val to = (moveTo + 8).coerceAtMost(routePoints.size - 1)
            if (to > from) {
                val minX = routePoints.subList(from, to + 1).minOf { it.x }
                val maxX = routePoints.subList(from, to + 1).maxOf { it.x }
                val minY = routePoints.subList(from, to + 1).minOf { it.y }
                val maxY = routePoints.subList(from, to + 1).maxOf { it.y }

                val centerX = (minX + maxX) / 2f
                val centerY = (minY + maxY) / 2f

                val spanX = (maxX - minX).coerceAtLeast(300f)
                val spanY = (maxY - minY).coerceAtLeast(300f)
                val targetScale = (srcWidth / spanX).coerceAtMost(srcHeight / spanY).coerceAtMost(3f)

                scale = targetScale
                offset = Offset(
                    x = -(centerX - srcWidth / 2f) * targetScale,
                    y = -(centerY - srcHeight / 2f) * targetScale
                )
            }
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
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offset.x
                    translationY = offset.y
                }
        )

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offset.x
                    translationY = offset.y
                }
        ) {
            // Точки маршрута
            routePoints.forEachIndexed { index, point ->
                val px = point.x / srcWidth * size.width
                val py = point.y / srcHeight * size.height
                val radius = if (index == 0 || index == routePoints.size - 1) 24f else 12f
                drawCircle(PointColor, radius, Offset(px, py))
            }

            // Фишки игроков (все, кроме анимируемой)
            playerPositions.forEachIndexed { idx, pos ->
                if (pos < routePoints.size) {
                    val point = routePoints[pos]
                    val px = point.x / srcWidth * size.width
                    val py = point.y / srcHeight * size.height
                    val color = Color(playerColors.getOrElse(idx) { 0xFF4CAF50 })
                    drawCircle(color, 20f, Offset(px, py))
                }
            }

            // Анимируемая фишка + кольцо-цель
            if (isMoving && moveFrom != moveTo) {
                val posIndex = animatedPos.toInt().coerceIn(0, routePoints.size - 1)
                val point = routePoints[posIndex]
                val px = point.x / srcWidth * size.width
                val py = point.y / srcHeight * size.height
                val color = Color(playerColors.getOrElse(currentPlayerIndex) { 0xFF4CAF50 })
                drawCircle(color, 22f, Offset(px, py))

                // Кольцо-цель (круг без заливки) в точке moveTo
                val target = routePoints[moveTo.coerceIn(0, routePoints.size - 1)]
                val tx = target.x / srcWidth * size.width
                val ty = target.y / srcHeight * size.height
                drawCircle(
                    color = color,
                    radius = 24f,
                    center = Offset(tx, ty),
                    style = Stroke(width = 4f)
                )
            }
        }
    }
}
