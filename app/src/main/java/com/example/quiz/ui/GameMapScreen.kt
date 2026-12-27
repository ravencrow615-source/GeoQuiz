package com.example.quiz.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.quiz.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
    val scope = rememberCoroutineScope()

    // Размер исходной карты
    val srcWidth = 3648f
    val srcHeight = 4544f

    // Состояние зума/сдвига
    var scale by remember { mutableStateOf(mapScale) }
    var offset by remember { mutableStateOf(mapOffset) }

    // Позиция фишки для анимации (индекс точки)
    var animatedPos by remember { mutableStateOf(moveFrom.toFloat()) }

    // При старте анимации — плавно двигаем фишку по точкам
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

    // Отрисовка карты и точек
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MapBg),
        contentAlignment = Alignment.Center
    ) {
        // Карта (с зумом)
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

        // Canvas для точек и фишек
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
            // Рисуем точки маршрута
            routePoints.forEachIndexed { index, point ->
                val px = point.x / srcWidth * size.width
                val py = point.y / srcHeight * size.height

                val radius = when (index) {
                    0, routePoints.size - 1 -> 24f   // старт/финиш
                    else -> 12f
                }

                drawCircle(
                    color = PointColor,
                    radius = radius,
                    center = Offset(px, py)
                )
            }

            // Рисуем фишки игроков
            playerPositions.forEachIndexed { idx, pos ->
                if (pos < routePoints.size) {
                    val point = routePoints[pos]
                    val px = point.x / srcWidth * size.width
                    val py = point.y / srcHeight * size.height
                    val color = Color(playerColors.getOrElse(idx) { 0xFF4CAF50 })

                    drawCircle(
                        color = color,
                        radius = 20f,
                        center = Offset(px, py)
                    )
                }
            }

            // Рисуем анимируемую фишку (текущего игрока)
            if (isMoving && moveFrom != moveTo) {
                val posIndex = animatedPos.toInt().coerceIn(0, routePoints.size - 1)
                val point = routePoints[posIndex]
                val px = point.x / srcWidth * size.width
                val py = point.y / srcHeight * size.height
                val color = Color(playerColors.getOrElse(currentPlayerIndex) { 0xFF4CAF50 })

                drawCircle(
                    color = color,
                    radius = 22f,
                    center = Offset(px, py)
                )
            }
        }
    }
}
