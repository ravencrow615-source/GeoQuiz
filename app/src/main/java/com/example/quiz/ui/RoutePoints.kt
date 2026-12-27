package com.example.quiz.ui

import androidx.compose.ui.geometry.Offset

// Тестовый маршрут — 100 точек, плавная волна от низа-слева к верху-справа
// Размер исходной карты: 3648 x 4544
val testRoutePoints: List<Offset> = buildList {
    val count = 100
    val startX = 500f
    val startY = 4200f
    val endX = 3200f
    val endY = 400f

    for (i in 0 until count) {
        val t = i / (count - 1).toFloat()
        // Базовая линия (диагональ)
        val baseX = startX + (endX - startX) * t
        val baseY = startY + (endY - startY) * t
        // Волна вбок (синус)
        val wave = kotlin.math.sin(t * 6f * Math.PI.toFloat()) * 220f
        // Немного вверх-вниз для «дыхания»
        val waveY = kotlin.math.cos(t * 4f * Math.PI.toFloat()) * 80f

        val x = (baseX + wave).coerceIn(100f, 3548f)
        val y = (baseY + waveY).coerceIn(100f, 4444f)

        add(Offset(x, y))
    }
}
