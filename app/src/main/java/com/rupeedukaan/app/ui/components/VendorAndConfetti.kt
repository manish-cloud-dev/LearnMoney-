package com.rupeedukaan.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun IndianShopkeeperCanvas(
    isSpeaking: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "vendor_anim")
    val mouthOpenFactor by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = if (isSpeaking) 1.0f else 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(180, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mouth_talk"
    )
    val waveAngle by infiniteTransition.animateFloat(
        initialValue = -8f,
        targetValue = if (isSpeaking) 18f else 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hand_wave"
    )

    Canvas(modifier = modifier.size(104.dp)) {
        val w = size.width
        val h = size.height

        // Kurta Torso
        drawRoundRect(
            color = Color(0xFFFF7043),
            topLeft = Offset(w * 0.22f, h * 0.62f),
            size = Size(w * 0.56f, h * 0.36f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(24f, 24f)
        )
        // Nehru Vest
        drawRoundRect(
            color = Color(0xFF3949AB),
            topLeft = Offset(w * 0.28f, h * 0.62f),
            size = Size(w * 0.44f, h * 0.36f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f)
        )

        // Waving Hand
        rotate(degrees = waveAngle, pivot = Offset(w * 0.82f, h * 0.72f)) {
            drawCircle(
                color = Color(0xFFD79B6E),
                radius = w * 0.08f,
                center = Offset(w * 0.86f, h * 0.56f)
            )
        }

        // Face
        drawCircle(
            color = Color(0xFFE0A97D),
            radius = w * 0.24f,
            center = Offset(w * 0.5f, h * 0.40f)
        )

        // Turban / Safa
        drawArc(
            color = Color(0xFFFFB300),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.24f, h * 0.10f),
            size = Size(w * 0.52f, h * 0.36f)
        )
        drawCircle(
            color = Color(0xFFD84315),
            radius = w * 0.05f,
            center = Offset(w * 0.5f, h * 0.16f)
        )

        // Eyes & Glasses
        val eyeY = h * 0.38f
        drawCircle(Color(0xFF212121), radius = 4.5f, center = Offset(w * 0.41f, eyeY))
        drawCircle(Color(0xFF212121), radius = 4.5f, center = Offset(w * 0.59f, eyeY))
        drawCircle(Color(0xFF5D4037), radius = 11f, center = Offset(w * 0.41f, eyeY), style = Stroke(2.5f))
        drawCircle(Color(0xFF5D4037), radius = 11f, center = Offset(w * 0.59f, eyeY), style = Stroke(2.5f))
        drawLine(Color(0xFF5D4037), Offset(w * 0.46f, eyeY), Offset(w * 0.54f, eyeY), strokeWidth = 2.5f)

        // Friendly Mustache
        val mustache = Path().apply {
            moveTo(w * 0.37f, h * 0.47f)
            quadraticTo(w * 0.50f, h * 0.42f, w * 0.63f, h * 0.47f)
        }
        drawPath(mustache, color = Color(0xFF3E2723), style = Stroke(width = 6f, cap = StrokeCap.Round))

        // Animated Mouth
        if (isSpeaking) {
            drawOval(
                color = Color(0xFFB71C1C),
                topLeft = Offset(w * 0.44f, h * 0.49f),
                size = Size(w * 0.12f, h * (0.04f + 0.06f * mouthOpenFactor))
            )
        } else {
            drawArc(
                color = Color(0xFF3E2723),
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(w * 0.42f, h * 0.46f),
                size = Size(w * 0.16f, h * 0.09f),
                style = Stroke(width = 4f, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
fun CelebrationConfettiOverlay(modifier: Modifier = Modifier) {
    val particles = remember {
        val colors = listOf(
            Color(0xFFFFB300), Color(0xFFE53935), Color(0xFF43A047),
            Color(0xFF1E88E5), Color(0xFF8E24AA), Color(0xFFFF7043)
        )
        List(45) {
            ConfettiParticle(
                angleRad = Random.nextFloat() * 6.28f,
                speed = Random.nextFloat() * 340f + 120f,
                color = colors[it % colors.size],
                radius = Random.nextFloat() * 8f + 5f
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "confetti")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing)),
        label = "burst"
    )

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height * 0.38f
        particles.forEach { p ->
            val dist = p.speed * progress
            val x = cx + cos(p.angleRad) * dist
            val y = cy + sin(p.angleRad) * dist + (progress * progress * 180f)
            drawCircle(
                color = p.color.copy(alpha = 1f - progress * 0.7f),
                radius = p.radius,
                center = Offset(x, y)
            )
        }
    }
}

private data class ConfettiParticle(
    val angleRad: Float,
    val speed: Float,
    val color: Color,
    val radius: Float
)
