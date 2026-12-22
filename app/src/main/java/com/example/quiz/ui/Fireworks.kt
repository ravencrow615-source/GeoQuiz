package com.example.quiz.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class BurstParticle(
    val angle: Float,
    val speed: Float,
    val color: Color,
    val size: Float
)

private data class ConfettiParticle(
    val x: Float,
    val startDelay: Float,
    val color: Color,
    val width: Float,
    val height: Float,
    val rotation: Float
)

@Composable
fun Fireworks(
    modifier: Modifier = Modifier,
    trigger: Boolean = true
) {
    if (!trigger) return

    val palette = listOf(
        Color(0xFFF29F05),
        Color(0xFF1E88E5),
        Color(0xFFE53935),
        Color(0xFF4CAF50),
        Color(0xFFFFEB3B),
        Color(0xFF9C27B0)
    )

    var burstParticles by remember { mutableStateOf(emptyList<BurstParticle>()) }
    val burstProgress = remember { Animatable(0f) }

    LaunchedEffect(trigger) {
        if (trigger) {
            while (true) {
                burstParticles = List(80) {
                    BurstParticle(
                        angle = Random.nextFloat() * 360f,
                        speed = Random.nextFloat() * 0.8f + 0.4f,
                        color = palette.random(),
                        size = Random.nextFloat() * 6f + 3f
                    )
                }
                burstProgress.snapTo(0f)
                burstProgress.animateTo(
                    targetValue = 1.3f,
                    animationSpec = tween(durationMillis = 2500, easing = LinearEasing)
                )
                delay(300)
            }
        }
    }

    var confetti by remember { mutableStateOf(emptyList<ConfettiParticle>()) }
    val confettiProgress = remember { Animatable(0f) }

    LaunchedEffect(trigger) {
        if (trigger) {
            while (true) {
                confetti = List(80) {
                    ConfettiParticle(
                        x = Random.nextFloat(),
                        startDelay = Random.nextFloat() * 0.4f,
                        color = palette.random(),
                        width = Random.nextFloat() * 8f + 6f,
                        height = Random.nextFloat() * 12f + 8f,
                        rotation = Random.nextFloat() * 360f
                    )
                }
                confettiProgress.snapTo(0f)
                confettiProgress.animateTo(
                    targetValue = 1.3f,
                    animationSpec = tween(durationMillis = 7500, easing = LinearEasing)
                )
                delay(300)
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val bp = burstProgress.value
        val burstPart = (bp / 0.8f).coerceIn(0f, 1f)
        val burstAlpha = (1f - burstPart).coerceIn(0f, 1f)
        val center = Offset(size.width / 2f, size.height / 3f)
        val maxRadius = size.minDimension * 0.45f

        burstParticles.forEach { particle ->
            val distance = maxRadius * particle.speed * burstPart
            val angleRad = Math.toRadians(particle.angle.toDouble())
            val x = center.x + cos(angleRad).toFloat() * distance
            val y = center.y + sin(angleRad).toFloat() * distance
            drawCircle(
                color = particle.color.copy(alpha = burstAlpha),
                radius = particle.size,
                center = Offset(x, y)
            )
        }

        val cp = confettiProgress.value
        confetti.forEach { c ->
            val localProgress = ((cp - c.startDelay) / (1.3f - c.startDelay)).coerceIn(0f, 1f)
            val y = localProgress * (size.height + c.height) - c.height
            val x = c.x * size.width + sin(localProgress * 6f + c.rotation) * 40f

            drawRect(
                color = c.color.copy(alpha = 0.85f),
                topLeft = Offset(x, y),
                size = Size(c.width, c.height)
            )
        }
    }
}
