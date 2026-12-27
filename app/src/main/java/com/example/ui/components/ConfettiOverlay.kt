package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.ui.theme.BrassGold
import com.example.ui.theme.LudoBlue
import com.example.ui.theme.LudoGreen
import com.example.ui.theme.LudoRed
import com.example.ui.theme.LudoYellow
import kotlin.random.Random

private data class ConfettiParticle(
  val xFraction: Float,
  val startOffset: Float,
  val speed: Float,
  val sizeDp: Float,
  val spin: Float,
  val color: Color,
  val wobble: Float,
)

@Composable
fun ConfettiOverlay(
  modifier: Modifier = Modifier,
) {
  val particles = remember {
    val palette = listOf(LudoRed, LudoGreen, LudoYellow, LudoBlue, BrassGold)
    val rng = Random(42)
    List(44) {
      ConfettiParticle(
        xFraction = rng.nextFloat(),
        startOffset = rng.nextFloat(),
        speed = 0.65f + rng.nextFloat() * 0.7f,
        sizeDp = 6f + rng.nextFloat() * 6f,
        spin = (rng.nextFloat() - 0.5f) * 360f,
        color = palette[it % palette.size],
        wobble = (rng.nextFloat() - 0.5f) * 40f,
      )
    }
  }

  val infinite = rememberInfiniteTransition(label = "confetti")
  val progress by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 3600, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "confetti_progress",
  )

  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    particles.forEach { p ->
      val t = (progress * p.speed + p.startOffset) % 1f
      val x = p.xFraction * w + kotlin.math.sin(t * 6.28f) * p.wobble
      val y = t * (h + 60f) - 30f
      val s = p.sizeDp * density
      rotate(degrees = p.spin + t * 360f, pivot = Offset(x, y)) {
        drawRect(
          color = p.color.copy(alpha = (1f - t * 0.35f).coerceIn(0f, 1f)),
          topLeft = Offset(x - s / 2f, y - s * 0.3f),
          size = Size(s, s * 0.6f),
        )
      }
    }
  }
}
